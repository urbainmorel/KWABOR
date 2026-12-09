begin;

select plan(18);

insert into auth.users (id, aud, role, email, encrypted_password, email_confirmed_at, created_at, updated_at)
values
  ('b4100000-0000-4000-8000-000000000001', 'authenticated', 'authenticated', 'no-name-review@kwabor.test', '', now(), now(), now()),
  ('b4100000-0000-4000-8000-000000000002', 'authenticated', 'authenticated', 'named-review@kwabor.test', '', now(), now(), now()),
  ('b4100000-0000-4000-8000-000000000003', 'authenticated', 'authenticated', 'incomplete-review@kwabor.test', '', now(), now(), now());

insert into public.profiles (user_id, first_name, onboarding_completed_at)
values
  ('b4100000-0000-4000-8000-000000000001', null, now()),
  ('b4100000-0000-4000-8000-000000000002', 'Koffi', now()),
  ('b4100000-0000-4000-8000-000000000003', 'Afi', null);

update public.listings set status = 'archive' where id = '00000000-0000-4000-8000-000000000102';

select ok(
  not has_function_privilege('anon', 'public.get_my_listing_review_v1(uuid,uuid)', 'execute')
  and not has_function_privilege('anon', 'public.save_listing_review_v1(uuid,uuid,integer,text,text,integer)', 'execute'),
  'anonymous users cannot read an author draft or submit an opinion'
);

set local role authenticated;
set local request.jwt.claim.sub = 'b4100000-0000-4000-8000-000000000001';

select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 5, 'Un avis'
  )$$,
  '22023', 'Review pseudonym required', 'an author without a first name must provide a pseudonym'
);
select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 6, 'Un avis', 'Voyage1'
  )$$,
  '22023', 'Invalid review details', 'rating above five is rejected'
);
select is(
  (select array[moderation_status, revision::text, review_text, pseudonym] from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 5, ' Un avis ', ' Voyage1 '
  )),
  array['pending', '1', 'Un avis', 'Voyage1'],
  'new review is private and awaits moderation'
);
select is(
  (select revision from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 5, 'Un avis', 'Voyage1'
  )),
  1,
  'identical submission can be retried without advancing revision'
);
select is(
  (select review_text from public.get_my_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101'
  )),
  'Un avis',
  'author can reopen their own pending review'
);
select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 5, 'Autre avis', 'Voyage1'
  )$$,
  '40001', 'Review revision changed', 'a different submission cannot overwrite an existing review without a revision'
);
select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000002', '00000000-0000-4000-8000-000000000101', 5, 'Un avis'
  )$$,
  '42501', 'Review author is unavailable', 'switching accounts cannot retarget a review submission'
);

reset role;
update app_private.listing_reviews set moderation_status = 'published'
where author_id = 'b4100000-0000-4000-8000-000000000001';

set local role authenticated;
select is(
  (select moderation_status from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 5, 'Un avis', 'Voyage1'
  )),
  'published',
  'retrying unchanged content never resets a moderation decision'
);
select is(
  (select author_name from public.list_published_listing_reviews_v1('00000000-0000-4000-8000-000000000101')),
  'Voyage1',
  'published review uses the submitted pseudonym when first name is absent'
);
select is(
  (select array[moderation_status, revision::text] from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 4, 'Avis corrigé', 'Voyage1', 1
  )),
  array['pending', '2'],
  'editing published content advances its revision and sends it back to moderation'
);
select is(
  (select count(*) from public.list_published_listing_reviews_v1('00000000-0000-4000-8000-000000000101')),
  0::bigint,
  'an edit is hidden from the public pending moderation'
);
select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 4, 'Autre correction', 'Voyage1', 1
  )$$,
  '40001', 'Review revision changed', 'an outdated editor cannot overwrite a newer revision'
);

set local request.jwt.claim.sub = 'b4100000-0000-4000-8000-000000000002';
select is(
  (select count(*) from public.get_my_listing_review_v1(
    'b4100000-0000-4000-8000-000000000002', '00000000-0000-4000-8000-000000000101'
  )),
  0::bigint,
  'another member cannot read a pending review'
);
select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000002', '00000000-0000-4000-8000-000000000102', 5, 'Un avis'
  )$$,
  'P0002', 'Published listing required', 'the author cannot submit on an archived listing'
);
select is(
  (select moderation_status from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000002', '00000000-0000-4000-8000-000000000101', 3, 'Mon avis'
  )),
  'pending',
  'an author with a profile first name can submit without a pseudonym'
);

set local request.jwt.claim.sub = 'b4100000-0000-4000-8000-000000000003';
select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000003', '00000000-0000-4000-8000-000000000101', 5, 'Un avis'
  )$$,
  '42501', 'Review author is unavailable', 'incomplete accounts cannot submit a review'
);

reset role;
insert into public.account_deletion_requests (user_id, idempotency_key)
values ('b4100000-0000-4000-8000-000000000001', 'b4200000-0000-4000-8000-000000000001');

set local role authenticated;
set local request.jwt.claim.sub = 'b4100000-0000-4000-8000-000000000001';
select throws_ok(
  $$select * from public.save_listing_review_v1(
    'b4100000-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000101', 5, 'Un avis', 'Voyage1', 2
  )$$,
  '42501', 'Review author is unavailable', 'a prepared account deletion fences review writes'
);

reset role;
select * from finish();
rollback;
