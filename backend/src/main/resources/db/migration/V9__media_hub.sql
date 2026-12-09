-- Media Hub: a content_creator tábla átalakítása az adatbázis terv "creator" táblájává,
-- plusz videók és partner jelentkezések

alter table content_creator rename to creator;
alter table creator rename column subscriber_count to followers;
alter table creator rename column image_url to avatar_url;

alter table creator
    alter column followers   type bigint,
    alter column handle      type varchar(64),
    alter column avatar_url  type varchar(500),
    alter column channel_url type varchar(500),
    add column display_name varchar(80),
    add column platform     varchar(16)  not null default 'YOUTUBE'
        check (platform in ('YOUTUBE', 'TIKTOK', 'TWITCH')),
    -- PARTNER = hivatalos partner program tagja, CREATOR = csak járt már a szerveren
    add column tier         varchar(16)  not null default 'CREATOR'
        check (tier in ('PARTNER', 'CREATOR')),
    -- a platform saját azonosítója (pl. YouTube channel id), későbbi automatikus szinkronhoz
    add column channel_id   varchar(64),
    add column featured     boolean      not null default false,
    add column visible      boolean      not null default true,
    add column sort_order   integer      not null default 0,
    add column description  varchar(300),
    add column updated_at   timestamptz  not null default now();

-- a meglévő soroknál a megjelenített név a handle, a sorrend pedig a követőszám szerinti
update creator set display_name = handle;
update creator c set sort_order = r.rn
from (select id, row_number() over (order by followers desc, id) as rn from creator) r
where c.id = r.id;

alter table creator alter column display_name set not null;
alter table creator add constraint creator_followers_check check (followers >= 0);

-- a creator_id null, ha hivatalos MineLush videó
create table media_video (
    id               bigint generated always as identity primary key,
    creator_id       bigint       references creator (id) on delete cascade,
    platform         varchar(16)  not null check (platform in ('YOUTUBE', 'TIKTOK', 'TWITCH')),
    -- a videó azonosítója a platformon (pl. YouTube video id)
    external_id      varchar(64)  not null,
    url              varchar(500) not null,
    title            varchar(200) not null,
    author_name      varchar(80),
    thumbnail_url    varchar(500),
    duration_seconds integer      check (duration_seconds >= 0),
    published_at     timestamptz,
    featured         boolean      not null default false,
    hidden           boolean      not null default false,
    -- MANUAL = admin vitte fel, később pl. YOUTUBE_SYNC
    source           varchar(16)  not null default 'MANUAL',
    created_at       timestamptz  not null default now(),
    unique (platform, external_id)
);

create index media_video_creator_idx on media_video (creator_id);
create index media_video_published_idx on media_video (published_at desc);

-- partner program jelentkezések (Media Hub űrlap)
create table creator_application (
    id          bigint generated always as identity primary key,
    name        varchar(80)   not null,
    platform    varchar(16)   not null check (platform in ('YOUTUBE', 'TIKTOK', 'TWITCH')),
    channel_url varchar(500)  not null,
    followers   bigint        not null check (followers >= 0),
    discord_tag varchar(64),
    message     varchar(2000) not null,
    status      varchar(16)   not null default 'PENDING'
        check (status in ('PENDING', 'ACCEPTED', 'REJECTED')),
    -- az IP sózott hash-e, csak a spam elleni limithez
    ip_hash     varchar(64),
    created_at  timestamptz   not null default now()
);

create index creator_application_status_idx on creator_application (status, created_at desc);
create index creator_application_ip_idx on creator_application (ip_hash, created_at);

-- admin műveletek naplója
create table admin_log (
    id         bigint generated always as identity primary key,
    actor      varchar(16)  not null,
    action     varchar(40)  not null,
    entity     varchar(40)  not null,
    entity_id  varchar(80),
    detail     varchar(300),
    ip         varchar(45),
    created_at timestamptz  not null default now()
);

create index admin_log_created_idx on admin_log (created_at desc);
