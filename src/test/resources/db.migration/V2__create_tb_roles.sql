CREATE TABLE tb_roles (
    role_id UUID NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL CHECK (role_name IN ('ROLE_USER', 'ROLE_STUDENT', 'ROLE_ADMIN', 'ROLE_INSTRUCTOR'))
);

