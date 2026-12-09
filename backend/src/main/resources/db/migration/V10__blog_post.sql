-- blogbejegyzések
create table blog_post (
    id           bigint generated always as identity primary key,
    slug         varchar(80)  not null unique,
    title        varchar(80)  not null,
    excerpt      varchar(200) not null,
    content      text         not null,
    category     varchar(30)  not null,
    cover_url    varchar(255) not null,
    published_at timestamptz  not null
);
