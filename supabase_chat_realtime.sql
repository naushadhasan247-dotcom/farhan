-- ============================================================================
-- X FLOX — Supabase Realtime Social, Chat, Username, Block & Follow Notifications
-- Run this entire script ONCE inside:
--   Supabase Dashboard -> SQL Editor -> New Query -> Paste -> Run
--
-- Firebase RTDB stays dedicated to Audio/Video Call signaling (calls, liveRooms).
-- Everything below runs in real time via Supabase Postgres + Realtime WebSockets.
-- ============================================================================

-- 1) Profiles & Unique Usernames
create table if not exists public.profiles (
  id text primary key,
  username text not null default '',
  display_name text not null default '',
  email text not null default '',
  photo_url text not null default '',
  bio text not null default '',
  short_code text not null default '',
  account_type text not null default 'Personal',
  is_suspended boolean not null default false,
  followers_count bigint not null default 0,
  face_verified boolean not null default false,
  fcm_token text not null default '',
  username_change_month text not null default '',
  username_change_count integer not null default 0,
  extra_username_credits integer not null default 0,
  created_at bigint not null default (extract(epoch from now()) * 1000)::bigint,
  updated_at bigint not null default (extract(epoch from now()) * 1000)::bigint
);

alter table public.profiles
  add column if not exists followers_count bigint not null default 0;

-- Enforce unique case-insensitive @username (ignores blank placeholder usernames)
create unique index if not exists idx_profiles_username_unique
  on public.profiles (lower(username))
  where username <> '';

-- 2) Follows (Following / Followers / Follow-Back)
create table if not exists public.follows (
  follower_id text not null,
  following_id text not null,
  created_at bigint not null default (extract(epoch from now()) * 1000)::bigint,
  primary key (follower_id, following_id),
  check (follower_id <> following_id)
);

create index if not exists idx_follows_following_id on public.follows (following_id);
create index if not exists idx_follows_follower_id on public.follows (follower_id);

-- 3) Blocks (Instagram-style mutual restriction)
create table if not exists public.blocks (
  blocker_id text not null,
  blocked_id text not null,
  created_at bigint not null default (extract(epoch from now()) * 1000)::bigint,
  primary key (blocker_id, blocked_id),
  check (blocker_id <> blocked_id)
);

create index if not exists idx_blocks_blocked_id on public.blocks (blocked_id);

-- Helper: returns true if either user has blocked the other
create or replace function public.is_blocked_between(user_a text, user_b text)
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1
    from public.blocks b
    where (b.blocker_id = user_a and b.blocked_id = user_b)
       or (b.blocker_id = user_b and b.blocked_id = user_a)
  );
$$;

-- 4) Real-Time Chat Messages
create table if not exists public.messages (
  id text primary key,
  chat_id text not null,
  sender_id text not null,
  receiver_id text not null,
  text text not null default '',
  image_url text not null default '',
  audio_url text not null default '',
  audio_duration_sec integer not null default 0,
  video_url text not null default '',
  reply_to_id text not null default '',
  reply_to_text text not null default '',
  poll_question text not null default '',
  poll_options jsonb not null default '[]'::jsonb,
  poll_votes jsonb not null default '{}'::jsonb,
  reactions jsonb not null default '{}'::jsonb,
  pinned boolean not null default false,
  created_at bigint not null default (extract(epoch from now()) * 1000)::bigint,
  expires_at bigint not null default 0
);

create index if not exists idx_messages_chat_created on public.messages (chat_id, created_at);
create index if not exists idx_messages_receiver_created on public.messages (receiver_id, created_at desc);

-- 5) Real-Time Social Notifications (Follow, Follow Back, etc.)
create table if not exists public.notifications (
  id text primary key,
  recipient_id text not null,
  actor_id text not null,
  actor_name text not null default '',
  actor_handle text not null default '',
  actor_photo_url text not null default '',
  type text not null default 'follow',
  title text not null default '',
  body text not null default '',
  is_read boolean not null default false,
  created_at bigint not null default (extract(epoch from now()) * 1000)::bigint
);

create index if not exists idx_notifications_recipient_created
  on public.notifications (recipient_id, created_at desc);

-- ============================================================================
-- TRIGGERS (Instagram-style Block + Automatic Real-Time Follow Notifications)
-- ============================================================================

-- When A blocks B -> automatically remove follows in both directions (like Instagram)
create or replace function public.handle_block_insert()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  delete from public.follows
  where (follower_id = new.blocker_id and following_id = new.blocked_id)
     or (follower_id = new.blocked_id and following_id = new.blocker_id);
  return new;
end;
$$;

drop trigger if exists trg_blocks_remove_follows on public.blocks;
create trigger trg_blocks_remove_follows
  after insert on public.blocks
  for each row execute function public.handle_block_insert();

-- When A follows B -> automatically create a real-time follow/follow_back notification for B
create or replace function public.handle_follow_insert_notification()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_actor_name text := '';
  v_actor_handle text := '';
  v_actor_photo text := '';
  v_is_follow_back boolean := false;
  v_type text := 'follow';
  v_title text := '';
  v_body text := '';
  v_notif_id text := 'follow_' || new.follower_id || '_' || new.following_id || '_' || (extract(epoch from now()) * 1000)::bigint::text;
begin
  -- Do not notify if blocked
  if public.is_blocked_between(new.follower_id, new.following_id) then
    return new;
  end if;

  select coalesce(nullif(display_name, ''), nullif(username, ''), 'Someone'),
         coalesce(username, ''),
         coalesce(photo_url, '')
    into v_actor_name, v_actor_handle, v_actor_photo
  from public.profiles
  where id = new.follower_id;

  select exists (
    select 1 from public.follows
    where follower_id = new.following_id
      and following_id = new.follower_id
  ) into v_is_follow_back;

  if v_is_follow_back then
    v_type := 'follow_back';
    v_title := v_actor_name || ' followed you back!';
    v_body := case when v_actor_handle <> '' then '@' || v_actor_handle || ' • You can now chat & call' else 'You can now chat & call' end;
  else
    v_type := 'follow';
    v_title := v_actor_name || ' started following you';
    v_body := case when v_actor_handle <> '' then '@' || v_actor_handle || ' • Tap to follow back' else 'Tap to follow back' end;
  end if;

  insert into public.notifications (
    id, recipient_id, actor_id, actor_name, actor_handle, actor_photo_url,
    type, title, body, is_read, created_at
  ) values (
    v_notif_id,
    new.following_id,
    new.follower_id,
    coalesce(v_actor_name, 'Someone'),
    coalesce(v_actor_handle, ''),
    coalesce(v_actor_photo, ''),
    v_type,
    v_title,
    v_body,
    false,
    (extract(epoch from now()) * 1000)::bigint
  );

  return new;
end;
$$;

drop trigger if exists trg_follows_notify on public.follows;
create trigger trg_follows_notify
  after insert on public.follows
  for each row execute function public.handle_follow_insert_notification();

-- ============================================================================
-- ROW LEVEL SECURITY (RLS)
-- ============================================================================

alter table public.profiles enable row level security;
alter table public.follows enable row level security;
alter table public.blocks enable row level security;
alter table public.messages enable row level security;
alter table public.notifications enable row level security;

-- Profiles: authenticated users can read all; insert/update only their own
drop policy if exists "profiles_select_auth" on public.profiles;
create policy "profiles_select_auth" on public.profiles
  for select using (auth.role() = 'authenticated');

drop policy if exists "profiles_insert_own" on public.profiles;
create policy "profiles_insert_own" on public.profiles
  for insert with check (auth.uid()::text = id);

drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own" on public.profiles
  for update using (auth.uid()::text = id)
  with check (auth.uid()::text = id);

-- Follows: authenticated users can read; only follower can insert/delete (blocked users cannot follow)
drop policy if exists "follows_select_auth" on public.follows;
create policy "follows_select_auth" on public.follows
  for select using (auth.role() = 'authenticated');

drop policy if exists "follows_insert_own" on public.follows;
create policy "follows_insert_own" on public.follows
  for insert with check (
    auth.uid()::text = follower_id
    and not public.is_blocked_between(follower_id, following_id)
  );

drop policy if exists "follows_delete_own" on public.follows;
create policy "follows_delete_own" on public.follows
  for delete using (auth.uid()::text = follower_id);

-- Blocks: users can see blocks involving themselves; only blocker can insert/delete
drop policy if exists "blocks_select_involved" on public.blocks;
create policy "blocks_select_involved" on public.blocks
  for select using (auth.uid()::text = blocker_id or auth.uid()::text = blocked_id);

drop policy if exists "blocks_insert_own" on public.blocks;
create policy "blocks_insert_own" on public.blocks
  for insert with check (auth.uid()::text = blocker_id);

drop policy if exists "blocks_delete_own" on public.blocks;
create policy "blocks_delete_own" on public.blocks
  for delete using (auth.uid()::text = blocker_id);

-- Messages: only sender/receiver can read; INSERT STRICTLY BLOCKED if either user blocked the other!
drop policy if exists "messages_select_participant" on public.messages;
create policy "messages_select_participant" on public.messages
  for select using (auth.uid()::text = sender_id or auth.uid()::text = receiver_id);

drop policy if exists "messages_insert_unblocked" on public.messages;
create policy "messages_insert_unblocked" on public.messages
  for insert with check (
    auth.uid()::text = sender_id
    and not public.is_blocked_between(sender_id, receiver_id)
  );

drop policy if exists "messages_update_participant" on public.messages;
create policy "messages_update_participant" on public.messages
  for update using (auth.uid()::text = sender_id or auth.uid()::text = receiver_id);

drop policy if exists "messages_delete_participant" on public.messages;
create policy "messages_delete_participant" on public.messages
  for delete using (auth.uid()::text = sender_id or auth.uid()::text = receiver_id);

-- Notifications: only recipient reads/updates/deletes; actors can also insert for another user if unblocked
drop policy if exists "notifications_select_recipient" on public.notifications;
create policy "notifications_select_recipient" on public.notifications
  for select using (auth.uid()::text = recipient_id);

drop policy if exists "notifications_insert_actor" on public.notifications;
create policy "notifications_insert_actor" on public.notifications
  for insert with check (
    auth.uid()::text = actor_id
    and not public.is_blocked_between(actor_id, recipient_id)
  );

drop policy if exists "notifications_update_recipient" on public.notifications;
create policy "notifications_update_recipient" on public.notifications
  for update using (auth.uid()::text = recipient_id);

drop policy if exists "notifications_delete_recipient" on public.notifications;
create policy "notifications_delete_recipient" on public.notifications
  for delete using (auth.uid()::text = recipient_id);

-- ============================================================================
-- ENABLE SUPABASE REALTIME (REPLICA IDENTITY FULL for DELETE payloads)
-- ============================================================================

alter table public.profiles replica identity full;
alter table public.follows replica identity full;
alter table public.blocks replica identity full;
alter table public.messages replica identity full;
alter table public.notifications replica identity full;

do $$
begin
  if not exists (
    select 1 from pg_publication_tables
    where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'profiles'
  ) then
    alter publication supabase_realtime add table public.profiles;
  end if;
  if not exists (
    select 1 from pg_publication_tables
    where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'follows'
  ) then
    alter publication supabase_realtime add table public.follows;
  end if;
  if not exists (
    select 1 from pg_publication_tables
    where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'blocks'
  ) then
    alter publication supabase_realtime add table public.blocks;
  end if;
  if not exists (
    select 1 from pg_publication_tables
    where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'messages'
  ) then
    alter publication supabase_realtime add table public.messages;
  end if;
  if not exists (
    select 1 from pg_publication_tables
    where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'notifications'
  ) then
    alter publication supabase_realtime add table public.notifications;
  end if;
end $$;
