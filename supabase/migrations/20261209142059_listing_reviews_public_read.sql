begin;

set local lock_timeout = '5s';

create table app_private.listing_reviews (
  id uuid primary key default gen_random_uuid(),
  listing_id uuid not null references public.listings (id) on delete cascade,
  author_id uuid not null references public.profiles (user_id) on delete cascade,
  rating smallint not null check (rating between 1 and 5),
  review_text text not null check (char_length(review_text) <= 2000 and review_text ~ '[^[:space:]]'),
  pseudonym text check (
    pseudonym = btrim(pseudonym)
    and char_length(pseudonym) between 1 and 40
    and pseudonym !~ '[[:cntrl:]]'
  ),
  moderation_status text not null default 'pending'
    check (moderation_status in ('pending', 'published', 'rejected', 'hidden')),
  created_at timestamptz not null default now() check (isfinite(created_at)),
  unique (author_id, listing_id)
);

alter table app_private.listing_reviews enable row level security;
revoke all on table app_private.listing_reviews from public, anon, authenticated;

create index listing_reviews_listing_recent_idx
  on app_private.listing_reviews (listing_id, moderation_status, created_at desc, id desc);

create index listing_reviews_listing_rating_idx
  on app_private.listing_reviews (listing_id, rating desc, created_at desc, id desc)
  where moderation_status = 'published';

create function app_private.list_published_listing_reviews_v1(
  p_listing_id uuid,
  p_sort text,
  p_after_created_at timestamptz,
  p_after_id uuid,
  p_after_rating integer
)
returns table (
  review_id uuid,
  rating smallint,
  review_text text,
  author_name text,
  created_at timestamptz,
  has_more boolean
)
language plpgsql
stable
security definer
set search_path = ''
as $$
begin
  if p_listing_id is null or p_sort is null or p_sort not in ('recent', 'highest_rated') then
    raise exception using errcode = '22023', message = 'Invalid review listing or sort';
  end if;

  if (p_after_created_at is null) <> (p_after_id is null)
    or (p_after_created_at is not null and not pg_catalog.isfinite(p_after_created_at))
    or (p_sort = 'recent' and p_after_rating is not null)
    or (p_sort = 'highest_rated' and (p_after_id is null) <> (p_after_rating is null))
    or (p_after_rating is not null and p_after_rating not between 1 and 5) then
    raise exception using errcode = '22023', message = 'Invalid review cursor';
  end if;

  return query
  with page as (
    select
      review.id,
      review.rating,
      review.review_text,
      coalesce(nullif(pg_catalog.btrim(profile.first_name), ''), review.pseudonym) as author_name,
      review.created_at,
      case when p_sort = 'highest_rated' then review.rating else 0 end as sort_rating
    from app_private.listing_reviews review
    join public.listings listing on listing.id = review.listing_id
    join public.profiles profile on profile.user_id = review.author_id
    where review.listing_id = p_listing_id
      and listing.status = 'publie'::public.listing_status
      and listing.published_at is not null
      and review.moderation_status = 'published'
      and profile.onboarding_completed_at is not null
      and app_private.profile_publication_allowed(profile.user_id)
      and (
        p_after_id is null
        or (
          case when p_sort = 'highest_rated' then review.rating else 0 end,
          review.created_at,
          review.id
        ) < (coalesce(p_after_rating, 0), p_after_created_at, p_after_id)
      )
    order by sort_rating desc, review.created_at desc, review.id desc
    limit 4
  )
  select page.id, page.rating, page.review_text, page.author_name, page.created_at, count(*) over () > 3
  from page
  order by page.sort_rating desc, page.created_at desc, page.id desc
  limit 3;
end;
$$;

revoke all on function app_private.list_published_listing_reviews_v1(uuid, text, timestamptz, uuid, integer)
from public, anon, authenticated, service_role;
grant execute on function app_private.list_published_listing_reviews_v1(uuid, text, timestamptz, uuid, integer)
to anon, authenticated;

create function public.list_published_listing_reviews_v1(
  p_listing_id uuid,
  p_sort text default 'recent',
  p_after_created_at timestamptz default null,
  p_after_id uuid default null,
  p_after_rating integer default null
)
returns table (
  review_id uuid,
  rating smallint,
  review_text text,
  author_name text,
  created_at timestamptz,
  has_more boolean
)
language sql
stable
security invoker
set search_path = ''
begin atomic
  -- Resolve the private function at definition time without granting schema access to guests.
  select * from app_private.list_published_listing_reviews_v1(
    p_listing_id, p_sort, p_after_created_at, p_after_id, p_after_rating
  );
end;

revoke all on function public.list_published_listing_reviews_v1(uuid, text, timestamptz, uuid, integer)
from public, anon, authenticated, service_role;
grant execute on function public.list_published_listing_reviews_v1(uuid, text, timestamptz, uuid, integer)
to anon, authenticated;

commit;
