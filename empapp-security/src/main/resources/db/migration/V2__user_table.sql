create table if not exists users (id serial primary key, username varchar(255) not null unique, password varchar(255) not null, role varchar(50) not null);

-- jelszó: admin
insert into users (username, password, role) values ('admin', '$2a$10$maSFljLOMr51AIb/G2VpNOciRQeIRyrxhqu99099OgMgW8ZqjzqxC', 'ADMIN');
-- jelszó: user
insert into users (username, password, role) values ('user', '$2a$10$QO8rlYhZt9ZSZVLxWES0M.iC04e35KK16bVZGMdUTno6T8nJdNyYq', 'USER');
