create table roles (
    id bigserial primary key,
    name varchar(50) not null unique,
    description varchar(150) not null
);

create table users (
    id bigserial primary key,
    email varchar(150) not null unique,
    password_hash varchar(255) not null,
    enabled boolean not null default true,
    created_at timestamp with time zone not null default now()
);

create table user_roles (
    user_id bigint not null references users(id) on delete cascade,
    role_id bigint not null references roles(id) on delete cascade,
    primary key (user_id, role_id)
);

create table refresh_tokens (
    id bigserial primary key,
    user_id bigint not null references users(id) on delete cascade,
    token_id varchar(100) not null unique,
    revoked boolean not null default false,
    expires_at timestamp with time zone not null,
    created_at timestamp with time zone not null default now()
);

insert into roles(name, description) values ('USER', 'Default application user')
on conflict (name) do nothing;

insert into roles(name, description) values ('ADMIN', 'System administrator')
on conflict (name) do nothing;
