begin;

select plan(16);

insert into auth.users (id, aud, role, email, encrypted_password, email_confirmed_at, created_at, updated_at)
select
  ('b3100000-0000-4000-8000-00000000000' || n)::uuid,
  'authenticated', 'authenticated', 'review-test-' || n || '@kwabor.test', '', now(), now(), now()
from generate_series(1, 7) as authors(n);

insert into public.profiles (user_id, first_name, last_name, onboarding_completed_at)
select
  ('b3100000-0000-4000-8000-00000000000' || n)::uuid,
  case n when 1 then 'Afi' when 2 then null else 'Auteur' end,
  'Nom privé',
  case when n < 7 then now() end
from generate_series(1, 7) as authors(n);

insert into app_private.listing_reviews (
  id, listing_id, author_id, rating, review_text, pseudonym, moderation_status, created_at
)
select
  ('b3200000-0000-4000-8000-00000000000' || n)::uuid,
  '00000000-0000-4000-8000-000000000101',
  ('b3100000-0000-4000-8000-00000000000' || n)::uuid,
  case n when 3 then 3 when 4 then 4 else 5 end,
  'Avis ' || n,
  case n when 1 then 'Pseudo ignoré' when 2 then 'Voyage2' end,
  case n when 5 then 'pending' when 6 then 'hidden' else 'published' end,
  timestamptz '2026-12-01 12:00:00+00'
    + case n when 1 then interval '2 days' when 2 then interval '2 days'
      when 3 then interval '1 day' when 4 then interval '0 days' else interval '3 days' end
from generate_series(1, 7) as authors(n);

insert into app_private.listing_reviews (listing_id, author_id, rating, review_text, moderation_status)
values (
  '00000000-0000-4000-8000-000000000102',
  'b3100000-0000-4000-8000-000000000001',
  5, 'Avis sur une autre fiche', 'published'
);

update public.listings
set status = 'archive'
where id = '00000000-0000-4000-8000-000000000102';

select ok(
  (select relrowsecurity from pg_class where oid = 'app_private.listing_reviews'::regclass),
  'private reviews have RLS'
);
select ok(
  not has_table_privilege('anon', 'app_private.listing_reviews', 'select'),
  'guests cannot read underlying rows'
);
select ok(
  not has_table_privilege('authenticated', 'app_private.listing_reviews', 'insert, update'),
  'clients cannot publish or edit rows directly'
);

set local role anon;

select is(
  (select array_agg(review_text) from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101'
  )),
  array['Avis 2', 'Avis 1', 'Avis 3'],
  'recent page excludes unrelated, hidden, pending and incomplete accounts and breaks timestamp ties'
);
select is(
  (select array_agg(author_name) from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101'
  )),
  array['Voyage2', 'Afi', 'Auteur'],
  'guest sees profile first name or review pseudonym when absent'
);
select is(
  (select array_agg(field order by field)
   from jsonb_object_keys(
     (select to_jsonb(review) from public.list_published_listing_reviews_v1(
       '00000000-0000-4000-8000-000000000101'
     ) review limit 1)
   ) as fields(field)),
  array['author_name', 'created_at', 'has_more', 'rating', 'review_id', 'review_text'],
  'public projection never includes account identity or family name'
);
select is(
  (select bool_and(has_more) from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101'
  )),
  true,
  'first page indicates a remaining review'
);
select is(
  (select array_agg(review_text) from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101', 'recent',
    '2026-12-02 12:00:00+00', 'b3200000-0000-4000-8000-000000000003'
  )),
  array['Avis 4'],
  'recent cursor reads the next page without repeating the anchor'
);
select is(
  (select array_agg(review_text) from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101', 'highest_rated'
  )),
  array['Avis 2', 'Avis 1', 'Avis 4'],
  'rating sort breaks rating and timestamp ties by ID'
);
select is(
  (select array_agg(review_text) from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101', 'highest_rated',
    '2026-12-01 12:00:00+00', 'b3200000-0000-4000-8000-000000000004', 4
  ) where not has_more),
  array['Avis 3'],
  'rating cursor includes the lower rated review and ends the result'
);
select is(
  (select count(*) from public.list_published_listing_reviews_v1('00000000-0000-4000-8000-000000000102')),
  0::bigint,
  'an archived listing hides all its reviews'
);
select throws_ok(
  $$select * from public.list_published_listing_reviews_v1('00000000-0000-4000-8000-000000000101', 'other')$$,
  '22023', 'Invalid review listing or sort', 'unknown sort is rejected'
);
select throws_ok(
  $$select * from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101', 'recent', null, 'b3200000-0000-4000-8000-000000000003'
  )$$,
  '22023', 'Invalid review cursor', 'incomplete cursor is rejected'
);

reset role;
insert into public.account_deletion_requests (user_id, idempotency_key)
values ('b3100000-0000-4000-8000-000000000002', 'b3300000-0000-4000-8000-000000000002');

set local role authenticated;
select is(
  (select array_agg(review_text) from public.list_published_listing_reviews_v1(
    '00000000-0000-4000-8000-000000000101'
  )),
  array['Avis 1', 'Avis 3', 'Avis 4'],
  'a prepared account deletion removes its review from public results'
);

reset role;
delete from auth.users where id = 'b3100000-0000-4000-8000-000000000001';

select is(
  (select count(*) from app_private.listing_reviews where author_id = 'b3100000-0000-4000-8000-000000000001'),
  0::bigint,
  'account deletion cascades to all reviews written by the account'
);
select is(
  (select count(*) from public.list_published_listing_reviews_v1('00000000-0000-4000-8000-000000000101')),
  2::bigint,
  'remaining reviews stay available after account deletion'
);

select * from finish();
rollback;
