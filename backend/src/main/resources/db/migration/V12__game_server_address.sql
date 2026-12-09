-- élő szerverállapotokhoz proxy mögötti szerverek belső címe
-- annyi hogy most ügye nem a vpsről fut szóval azokat majd akkor adjuk meg ha már vps-ről fut a web

alter table game_server
    add column host varchar(255),
    add column port integer check (port between 1 and 65535);

update game_server set host = '127.0.0.1', port = 25566 where name = 'SkyBlock';
update game_server set host = '127.0.0.1', port = 25567 where name = 'Survival';
update game_server set host = '127.0.0.1', port = 25568 where name = 'LifeSteal';

alter table game_server
    alter column host set not null,
    alter column port set not null;