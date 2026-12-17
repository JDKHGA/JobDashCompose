-- Deletes the caller's login. Their profile, listings and reviews go with it, and their unfinished
-- jobs end. The app deletes their photos first, through the storage API.
create or replace function public.delete_my_account() returns void
language sql security definer set search_path = '' as $$
  update public.bookings
    set status = case when status = 'PENDING' and owner_id = auth.uid() then 'DECLINED' else 'CANCELLED' end
    where status in ('PENDING', 'ACCEPTED') and auth.uid() in (owner_id, applicant_id);
  delete from auth.users where id = auth.uid();
$$;
