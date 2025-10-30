--We are using this schema file because we are using in memory database h2.
--If we are using proper database like oracle, mysql then we don't need this file.
--Also, this schema is used to generate table in memory and when application stops it gets deleted.
--So basically this file is used to create table on every application startup. Spring is configured to use this file automatically.

create table users (
username varchar_ignorecase(50) not null primary key,
password varchar_ignorecase(500) not null,
enabled boolean not null
);

create table authorities (
username varchar_ignorecase(50) not null,
authority varchar_ignorecase(50) not null,
constraint fk_authorities_users foreign key(username) references users(username)
);

create unique index ix_auth_username on authorities (username, authority);