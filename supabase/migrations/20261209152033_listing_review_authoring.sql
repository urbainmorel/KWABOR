begin;

set local lock_timeout = '5s';

alter table app_private.listing_reviews
  add column revision integer not null default 1 check (revision > 0);

create function app_private.require_listing_review_author(p_expected_account_id uuid)
returns uuid
language plpgsql
stable
security invoker
set search_path = ''
as $$
declare
  account_id uuid := (select auth.uid());
begin
  if account_id is null
    or account_id is distinct from p_expected_account_id
    or not app_private.current_user_has_completed_onboarding()
    or not app_private.profile_publication_allowed(account_id) then
    raise exception using errcode = '42501', message = 'Review author is unavailable';
  end if;
  return account_id;
end;
$$;

revoke all on function app_private.require_listing_review_author(uuid) from public, anon, authenticated, service_role;

create function app_private.get_my_listing_review_v1(p_expected_account_id uuid, p_listing_id uuid)
returns table (
  review_id uuid, rating smallint, review_text text, pseudonym text, moderation_status text, revision integer
)
language plpgsql
stable
security definer
set search_path = ''
as $$
declare
  account_id uuid := app_private.require_listing_review_author(p_expected_account_id);
begin
  return query
  select review.id, review.rating, review.review_text, review.pseudonym, review.moderation_status, review.revision
  from app_private.listing_reviews review
  where review.author_id = account_id and review.listing_id = p_listing_id;
end;
$$;

create function app_private.save_listing_review_v1(
  p_expected_account_id uuid,
  p_listing_id uuid,
  p_rating integer,
  p_review_text text,
  p_pseudonym text,
  p_expected_revision integer
)
returns table (
  review_id uuid, rating smallint, review_text text, pseudonym text, moderation_status text, revision integer
)
language plpgsql
volatile
security definer
set search_path = ''
as $$
declare
  account_id uuid := (select auth.uid());
  normalized_text text := pg_catalog.btrim(p_review_text);
  normalized_pseudonym text := nullif(pg_catalog.btrim(p_pseudonym), '');
  saved app_private.listing_reviews%rowtype;
begin
  if account_id is null or account_id is distinct from p_expected_account_id then
    raise exception using errcode = '42501', message = 'Review author is unavailable';
  end if;

  -- Use the same account lock as deletion so a queued write cannot recreate an erased review.
  perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended(account_id::text, 0));
  account_id := app_private.require_listing_review_author(p_expected_account_id);

  if p_listing_id is null
    or p_rating is null or p_rating not between 1 and 5
    or normalized_text is null or char_length(normalized_text) > 2000 or normalized_text !~ '[^[:space:]]'
    or char_length(normalized_pseudonym) > 40
    or normalized_pseudonym ~ '[[:cntrl:]]'
    or normalized_pseudonym !~ '[^[:space:]]'
    or (p_expected_revision is not null and p_expected_revision <= 0) then
    raise exception using errcode = '22023', message = 'Invalid review details';
  end if;

  if normalized_pseudonym is null and not exists (
    select 1 from public.profiles profile
    where profile.user_id = account_id and profile.first_name ~ '[^[:space:]]'
  ) then
    raise exception using errcode = '22023', message = 'Review pseudonym required';
  end if;

  perform 1 from public.listings listing
  where listing.id = p_listing_id and listing.status = 'publie'::public.listing_status
    and listing.published_at is not null
  for share;
  if not found then
    raise exception using errcode = 'P0002', message = 'Published listing required';
  end if;

  select review.* into saved
  from app_private.listing_reviews review
  where review.author_id = account_id and review.listing_id = p_listing_id
  for update;

  if saved.id is null and p_expected_revision is null then
    insert into app_private.listing_reviews (listing_id, author_id, rating, review_text, pseudonym)
    values (p_listing_id, account_id, p_rating, normalized_text, normalized_pseudonym)
    returning * into saved;
  elsif saved.id is not null
    and (saved.rating, saved.review_text, saved.pseudonym)
      is not distinct from (p_rating::smallint, normalized_text, normalized_pseudonym) then
    null;
  elsif saved.id is not null and saved.revision = p_expected_revision then
    update app_private.listing_reviews review
    set rating = p_rating, review_text = normalized_text, pseudonym = normalized_pseudonym,
        moderation_status = 'pending', revision = review.revision + 1
    where review.id = saved.id
    returning review.* into saved;
  else
    raise exception using errcode = '40001', message = 'Review revision changed';
  end if;

  return query select saved.id, saved.rating, saved.review_text, saved.pseudonym, saved.moderation_status, saved.revision;
end;
$$;

revoke all on function app_private.get_my_listing_review_v1(uuid, uuid) from public, anon, authenticated, service_role;
grant execute on function app_private.get_my_listing_review_v1(uuid, uuid) to authenticated;
revoke all on function app_private.save_listing_review_v1(uuid, uuid, integer, text, text, integer)
from public, anon, authenticated, service_role;
grant execute on function app_private.save_listing_review_v1(uuid, uuid, integer, text, text, integer) to authenticated;

create function public.get_my_listing_review_v1(p_expected_account_id uuid, p_listing_id uuid)
returns table (
  review_id uuid, rating smallint, review_text text, pseudonym text, moderation_status text, revision integer
)
language sql
stable
security invoker
set search_path = ''
begin atomic
  select * from app_private.get_my_listing_review_v1(p_expected_account_id, p_listing_id);
end;

create function public.save_listing_review_v1(
  p_expected_account_id uuid,
  p_listing_id uuid,
  p_rating integer,
  p_review_text text,
  p_pseudonym text default null,
  p_expected_revision integer default null
)
returns table (
  review_id uuid, rating smallint, review_text text, pseudonym text, moderation_status text, revision integer
)
language sql
volatile
security invoker
set search_path = ''
begin atomic
  select * from app_private.save_listing_review_v1(
    p_expected_account_id, p_listing_id, p_rating, p_review_text, p_pseudonym, p_expected_revision
  );
end;

revoke all on function public.get_my_listing_review_v1(uuid, uuid) from public, anon, authenticated, service_role;
grant execute on function public.get_my_listing_review_v1(uuid, uuid) to authenticated;
revoke all on function public.save_listing_review_v1(uuid, uuid, integer, text, text, integer)
from public, anon, authenticated, service_role;
grant execute on function public.save_listing_review_v1(uuid, uuid, integer, text, text, integer) to authenticated;

commit;
