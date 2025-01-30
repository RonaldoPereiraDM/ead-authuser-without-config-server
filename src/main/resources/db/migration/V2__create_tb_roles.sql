create type role_type as enum (
    'ROLE_USER',
    'ROLE_STUDENT',
    'ROLE_ADMIN',
    'ROLE_INSTRUCTOR'
    );

CREATE TABLE tb_roles (
    role_id UUID NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    role_name role_type NOT NULL
);

