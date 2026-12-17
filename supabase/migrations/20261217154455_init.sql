-- JobDash. People post services they offer and jobs they need done, and others answer them.
-- Every table is closed by default: what a signed-in person may do is granted at the end.

create table public.profiles (
  id uuid primary key references auth.users on delete cascade,
  first_name text not null check (char_length(first_name) between 1 and 50),
  last_name text not null check (char_length(last_name) between 1 and 50),
  city text not null check (char_length(city) between 1 and 50),
  bio text not null default '' check (char_length(bio) <= 500),
  photo text check (char_length(photo) <= 200),
  created_at timestamptz not null default now()
);

create table public.listings (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null default auth.uid() references public.profiles on delete cascade,
  type text not null check (type in ('OFFER', 'REQUEST')),
  title text not null check (char_length(title) between 1 and 80),
  category text not null check (char_length(category) between 1 and 50),
  description text not null check (char_length(description) between 1 and 2000),
  price_ghs integer not null check (price_ghs between 1 and 1000000),
  duration text not null check (char_length(duration) between 1 and 50),
  city text not null check (char_length(city) between 1 and 50),
  photos text[] not null default '{}' check (cardinality(photos) <= 5),
  open boolean not null default true,
  created_at timestamptz not null default now()
);
create index on public.listings (owner_id);
create index on public.listings (created_at desc) where open;

-- Someone asking for an offered service, or applying to do a requested job.
-- People's ids have no foreign key here or in messages, so the other person keeps their history
-- when an account is deleted.
create table public.bookings (
  id uuid primary key default gen_random_uuid(),
  listing_id uuid references public.listings on delete set null,
  listing_title text not null,
  listing_type text not null,
  owner_id uuid not null,
  applicant_id uuid not null,
  worker_id uuid not null generated always as
    (case when listing_type = 'OFFER' then owner_id else applicant_id end) stored,
  client_id uuid not null generated always as
    (case when listing_type = 'OFFER' then applicant_id else owner_id end) stored,
  message text not null default '' check (char_length(message) <= 1000),
  price_ghs integer not null check (price_ghs between 1 and 1000000),
  status text not null default 'PENDING'
    check (status in ('PENDING', 'ACCEPTED', 'DECLINED', 'CANCELLED', 'COMPLETED')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index on public.bookings (owner_id);
create index on public.bookings (applicant_id);
create unique index one_active_booking on public.bookings (listing_id, applicant_id)
  where status in ('PENDING', 'ACCEPTED');

-- One review per finished job, written by the client
create table public.reviews (
  booking_id uuid primary key references public.bookings on delete cascade,
  worker_id uuid not null references public.profiles on delete cascade,
  client_id uuid not null,
  listing_title text not null,
  rating integer not null check (rating between 1 and 5),
  comment text not null default '' check (char_length(comment) <= 1000),
  created_at timestamptz not null default now()
);
create index on public.reviews (worker_id);

create table public.messages (
  id uuid primary key default gen_random_uuid(),
  sender_id uuid not null default auth.uid(),
  recipient_id uuid not null check (recipient_id <> sender_id),
  text text not null check (char_length(text) between 1 and 2000),
  created_at timestamptz not null default now(),
  read_at timestamptz
);
create index on public.messages (sender_id, recipient_id, created_at desc);
create index on public.messages (recipient_id, sender_id, created_at desc);

-- Problem reports. Read them in the dashboard.
create table public.feedback (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null default auth.uid(),
  subject text not null check (char_length(subject) between 1 and 200),
  message text not null check (char_length(message) between 1 and 2000),
  created_at timestamptz not null default now()
);

-- The app sends only the listing, message and price. The rest is copied from the listing.
create function public.fill_booking() returns trigger
language plpgsql set search_path = '' as $$
declare
  listing public.listings;
begin
  select * into listing from public.listings where id = new.listing_id;
  if listing.id is null or not listing.open then
    raise exception 'listing_closed';
  end if;
  if listing.owner_id = auth.uid() then
    raise exception 'own_listing';
  end if;
  new.listing_title := listing.title;
  new.listing_type := listing.type;
  new.owner_id := listing.owner_id;
  new.applicant_id := auth.uid();
  new.status := 'PENDING';
  return new;
end $$;
create trigger fill_booking before insert on public.bookings
  for each row execute function public.fill_booking();

create function public.check_booking_status() returns trigger
language plpgsql set search_path = '' as $$
declare
  me uuid := auth.uid();
begin
  if not coalesce(
    (old.status = 'PENDING' and new.status in ('ACCEPTED', 'DECLINED') and me = old.owner_id)
    or (old.status = 'PENDING' and new.status = 'CANCELLED' and me = old.applicant_id)
    or (old.status = 'ACCEPTED' and new.status = 'CANCELLED' and me in (old.owner_id, old.applicant_id))
    or (old.status = 'ACCEPTED' and new.status = 'COMPLETED' and me = old.client_id),
    false
  ) then
    raise exception 'status_not_allowed';
  end if;
  new.updated_at := now();
  return new;
end $$;
create trigger check_booking_status before update of status on public.bookings
  for each row execute function public.check_booking_status();

create function public.fill_review() returns trigger
language plpgsql set search_path = '' as $$
declare
  booking public.bookings;
begin
  select * into booking from public.bookings
    where id = new.booking_id and client_id = auth.uid() and status = 'COMPLETED';
  if booking.id is null then
    raise exception 'review_not_allowed';
  end if;
  new.worker_id := booking.worker_id;
  new.client_id := booking.client_id;
  new.listing_title := booking.listing_title;
  return new;
end $$;
create trigger fill_review before insert on public.reviews
  for each row execute function public.fill_review();

-- Deletes the caller's login. Their profile, listings and reviews go with it.
-- The app deletes their photos first, through the storage API.
create function public.delete_my_account() returns void
language sql security definer set search_path = '' as $$
  delete from auth.users where id = auth.uid();
$$;

-- What the app's screens show. These follow the caller's own permissions.

create view public.listing_list with (security_invoker = on) as
  select l.*, p.first_name || ' ' || p.last_name as owner_name, p.photo as owner_photo,
    r.rating as owner_rating, r.reviews as owner_reviews
  from public.listings l
  join public.profiles p on p.id = l.owner_id
  cross join lateral (
    select avg(rating)::float8 as rating, count(*) as reviews
    from public.reviews where worker_id = l.owner_id
  ) r;

create view public.booking_list with (security_invoker = on) as
  select b.*, p.first_name || ' ' || p.last_name as other_name, p.photo as other_photo,
    exists (select from public.reviews r where r.booking_id = b.id) as reviewed
  from public.bookings b
  left join public.profiles p
    on p.id = case when b.owner_id = auth.uid() then b.applicant_id else b.owner_id end;

create view public.review_list with (security_invoker = on) as
  select r.*, p.first_name || ' ' || p.last_name as client_name
  from public.reviews r
  left join public.profiles p on p.id = r.client_id;

-- The latest message with each person
create view public.chat_list with (security_invoker = on) as
  select c.*, p.first_name || ' ' || p.last_name as other_name, p.photo as other_photo
  from (
    select distinct on (m.other_id) m.other_id, m.text, m.sender_id, m.created_at,
      count(*) filter (where m.recipient_id = auth.uid() and m.read_at is null)
        over (partition by m.other_id) as unread
    from (
      select *, case when sender_id = auth.uid() then recipient_id else sender_id end as other_id
      from public.messages
    ) m
    order by m.other_id, m.created_at desc
  ) c
  left join public.profiles p on p.id = c.other_id;

-- Permissions

revoke all on all tables in schema public from anon, authenticated;
revoke all on all functions in schema public from public, anon, authenticated;
grant execute on function public.delete_my_account() to authenticated;

alter table public.profiles enable row level security;
alter table public.listings enable row level security;
alter table public.bookings enable row level security;
alter table public.reviews enable row level security;
alter table public.messages enable row level security;
alter table public.feedback enable row level security;

grant select on public.profiles, public.listings, public.bookings, public.reviews, public.messages,
  public.listing_list, public.booking_list, public.review_list, public.chat_list to authenticated;

grant insert (id, first_name, last_name, city, bio, photo),
  update (id, first_name, last_name, city, bio, photo) on public.profiles to authenticated;
create policy "Members see profiles" on public.profiles
  for select to authenticated using (true);
create policy "People create their own profile" on public.profiles
  for insert to authenticated with check (id = (select auth.uid()));
create policy "People edit their own profile" on public.profiles
  for update to authenticated using (id = (select auth.uid())) with check (id = (select auth.uid()));

grant delete, insert (type, title, category, description, price_ghs, duration, city, photos, open),
  update (title, category, description, price_ghs, duration, city, photos, open)
  on public.listings to authenticated;
create policy "Members see listings" on public.listings
  for select to authenticated using (true);
create policy "People post their own listings" on public.listings
  for insert to authenticated with check (owner_id = (select auth.uid()));
create policy "People edit their own listings" on public.listings
  for update to authenticated using (owner_id = (select auth.uid()));
create policy "People delete their own listings" on public.listings
  for delete to authenticated using (owner_id = (select auth.uid()));

grant insert (listing_id, message, price_ghs), update (status) on public.bookings to authenticated;
create policy "Both people see a booking" on public.bookings
  for select to authenticated using ((select auth.uid()) in (owner_id, applicant_id));
create policy "People send their own requests" on public.bookings
  for insert to authenticated with check (applicant_id = (select auth.uid()));
create policy "Both people can move a booking on" on public.bookings
  for update to authenticated using ((select auth.uid()) in (owner_id, applicant_id));

grant insert (booking_id, rating, comment) on public.reviews to authenticated;
create policy "Members see reviews" on public.reviews
  for select to authenticated using (true);
create policy "Clients write their own reviews" on public.reviews
  for insert to authenticated with check (client_id = (select auth.uid()));

grant insert (recipient_id, text), update (read_at) on public.messages to authenticated;
create policy "Both people see a message" on public.messages
  for select to authenticated using ((select auth.uid()) in (sender_id, recipient_id));
create policy "People send messages to members" on public.messages
  for insert to authenticated with check (
    sender_id = (select auth.uid())
    and exists (select from public.profiles where id = recipient_id)
  );
create policy "Recipients mark messages read" on public.messages
  for update to authenticated using (recipient_id = (select auth.uid()));

grant insert (subject, message) on public.feedback to authenticated;
create policy "People send reports" on public.feedback
  for insert to authenticated with check (user_id = (select auth.uid()));

-- Photos. Anyone with a photo's unguessable address can view it; people change only their own,
-- which are in a folder named after their id.

insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
  values ('photos', 'photos', true, 1000000, '{image/jpeg}');
create policy "People list their own photos" on storage.objects for select to authenticated
  using (bucket_id = 'photos' and (storage.foldername(name))[1] = (select auth.uid())::text);
create policy "People add their own photos" on storage.objects for insert to authenticated
  with check (bucket_id = 'photos' and (storage.foldername(name))[1] = (select auth.uid())::text);
create policy "People delete their own photos" on storage.objects for delete to authenticated
  using (bucket_id = 'photos' and (storage.foldername(name))[1] = (select auth.uid())::text);

-- Tell the app straight away about new messages and changes to jobs
alter publication supabase_realtime add table public.messages, public.bookings;
