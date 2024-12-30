DELETE FROM tb_users;
-- 1
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    '55d956b5-0ca0-450f-b6da-a9f7476c62c3',
    'joao.silva',
    'joao.silva@gmail.com',
    'P@$$wOrd1',
    'João da Silva',
    'ACTIVE',
    'ADMIN',
    '11987654321',
    'https://example.com/images/joao_silva.jpg',
    NOW(),
    NOW()
);
-- 2
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    '0c9521d0-69de-467c-a588-031e3db33263',
    'maria.souza',
    'maria.souza@outlook.com',
    'S3cr3t!',
    'Maria Souza',
    'BLOCKED',
    'USER',
    '11912345678',
    'https://example.com/images/maria_souza.png',
    NOW(),
    NOW()
);
-- 3
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    'e1b6f1b8-c25d-40a1-9460-8c510cc478fa',
    'pedro.henrique',
    'pedro.henrique@yahoo.com',
    'P3dr0_H3nr1qu3',
    'Pedro Henrique',
    'ACTIVE',
    'STUDENT',
    '11998765432',
    'https://example.com/images/pedro_henrique.gif',
    NOW(),
    NOW()
);
-- 4
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    'e4258f17-4259-4df6-810a-967025175fd8',
    'ana.julia',
    'ana.julia@gmail.com',
    'An@Ju_123',
    'Ana Julia',
    'ACTIVE',
    'INSTRUCTOR',
    '11956789012',
    'https://example.com/images/ana_julia.jpeg',
    NOW(),
    NOW()
);
-- 5
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    'cb145ce3-011f-49f6-beb4-4f28da3518a4',
    'carlos.alberto',
    'carlos.alberto@outlook.com',
    'C@rl0s_Alb3rt0',
    'Carlos Alberto',
    'BLOCKED',
    'ADMIN',
    '11978901234',
    'https://example.com/images/carlos_alberto.png',
    NOW(),
    NOW()
);
-- 6
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    '8d9c89a5-6e67-4814-82aa-d1d5d57af502',
    'isabela.martins',
    'isabela.martins@yahoo.com',
    '1s@b3l@M@rt1ns',
    'Isabela Martins',
    'ACTIVE',
    'USER',
    '11987654321',
    'https://example.com/images/isabela_martins.jpg',
    NOW(),
    NOW()
);
-- 7
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    '2d93a8c1-1a34-4a06-bf1e-7f95f2252883',
    'gabriel.oliveira',
    'gabriel.oliveira@gmail.com',
    'G@br1el_0l1v31r@',
    'Gabriel Oliveira',
    'ACTIVE',
    'STUDENT',
    '11912345678',
    'https://example.com/images/gabriel_oliveira.png',
    NOW(),
    NOW()
);
-- 8
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    'f5b167c5-f207-468a-a933-68fc6a86122a',
    'fernanda.santos',
    'fernanda.santos@outlook.com',
    'F3rn@nd@S@nt0s',
    'Fernanda Santos',
    'BLOCKED',
    'INSTRUCTOR',
    '11998765432',
    'https://example.com/images/fernanda_santos.gif',
    NOW(),
    NOW()
);
-- 9
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    'c3792198-01b1-43ec-8fd0-76c0a3633523',
    'julia.ferreira',
    'julia.ferreira@yahoo.com',
    'Jul1@F3rr31r@',
    'Julia Ferreira',
    'ACTIVE',
    'USER',
    '11956789012',
    'https://example.com/images/julia_ferreira.jpeg',
    NOW(),
    NOW()
);
-- 10
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    '8ba18953-9093-45b0-9509-d4cbe5806409',
    'marcos.rodrigues',
    'marcos.rodrigues@gmail.com',
    'M@rc0s_R0dr1gu3s',
    'Marcos Rodrigues',
    'ACTIVE',
    'STUDENT',
    '11978901234',
    'https://example.com/images/marcos_rodrigues.png',
    NOW(),
    NOW()
);
-- 11
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
    '66d95ac3-2e75-4fee-9a6f-515d49f8caed',
    'joao.santos',
    'joao.santos@outlook.com',
    'J0@oS@nt0s',
    'joao Santos',
    'BLOCKED',
    'INSTRUCTOR',
    '11998765432',
    'https://example.com/images/fernanda_santos.gif',
    NOW(),
    NOW()
);
