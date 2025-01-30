DELETE FROM tb_users;

-- 0 USUÁRIO Vladimir Putin SEM CURSO
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           '546f8857-1938-4c6c-934c-da689c522680',
           'vladimir.putin',
           'vladimir.putin@gmail.com',
           'Vl@dimirPUT1N',
           'Vladimir Putin',
           'ACTIVE',
           'USER',
           '11987654321',
           'https://example.com/images/joao_silva.jpg',
           NOW(),
           NOW()
       );

-- 0  usuário para subscrever em um curso como instrutor
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           'a2d893b2-6662-4e10-b22c-6b6b823c68fb',
           'volodymyr.zelenskyy',
           'volodymyr.zelenskyy@gmail.com',
           'Zelenskyy@2025',
           'Volodymyr Zelenskyy',
           'ACTIVE',
           'USER',
           '11987654321',
           'https://example.com/images/joao_silva.jpg',
           NOW(),
           NOW()
       );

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
           'carlos.silva',
           'carlos.silva@outlook.com',
           'C@rl0sS1lv@',
           'Carlos Silva',
           'BLOCKED',
           'INSTRUCTOR',
           '11998765432',
           'https://example.com/images/carlos_silva.gif',
           NOW(),
           NOW()
       );

-----------------------------------------  APENAS USUÁRIOS ESTUDANTES  -----------------------------------------

-- Insert 11
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           '2291fdc7-3c3f-47a7-8fa1-eae75045e2a2',
           'maria.eduarda',
           'maria.eduarda@yahoo.com',
           'M@ria_3duard@',
           'Maria Eduarda',
           'ACTIVE',
           'STUDENT',
           '11998765432',
           'https://example.com/images/maria_eduarda.gif',
           NOW(),
           NOW()
       );

-- Insert 12
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           'b595f4cf-164d-4f7e-ba3b-470e830f3594',
           'maria.silva',
           'maria.silva@gmail.com',
           'M@r1a_S1lv@',
           'Maria Silva',
           'ACTIVE',
           'STUDENT',
           '11987654321',
           'https://example.com/images/maria_silva.jpg',
           NOW(),
           NOW()
       );

-- Insert 13
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           '9bc86cdb-4dec-4ee2-96ba-2abda5e7bc58',
           'joao.santos',
           'joao.santos@hotmail.com',
           'J0@0_S@nt0s',
           'João Santos',
           'ACTIVE',
           'STUDENT',
           '11976543210',
           'https://example.com/images/joao_santos.png',
           NOW(),
           NOW()
       );

-- Insert 14
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           '0c82de28-d528-4043-a955-f0a1a03ef2a8',
           'ana.oliveira',
           'ana.oliveira@outlook.com',
           '@n@_0l1v31r@',
           'Ana Oliveira',
           'ACTIVE',
           'STUDENT',
           '11965432109',
           'https://example.com/images/ana_oliveira.jpg',
           NOW(),
           NOW()
       );

-- Insert 15
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           'c06071ee-c2f4-4ed6-a77b-0e9337ae6651',
           'lucas.ferreira',
           'lucas.ferreira@gmail.com',
           'Luc@s_F3rr31r@',
           'Lucas Ferreira',
           'ACTIVE',
           'STUDENT',
           '11954321098',
           'https://example.com/images/lucas_ferreira.gif',
           NOW(),
           NOW()
       );

-- Insert 16
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           'f8528bf4-4c39-40b6-8195-3964830ad336',
           'julia.costa',
           'julia.costa@yahoo.com',
           'Jul1@_C0st@',
           'Julia Costa',
           'ACTIVE',
           'STUDENT',
           '11943210987',
           'https://example.com/images/julia_costa.png',
           NOW(),
           NOW()
       );

-- Insert 17
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           'db384f7c-94a8-4a93-8659-fcbf0354c042',
           'rafael.almeida',
           'rafael.almeida@hotmail.com',
           'R@f@3l_@lm31d@',
           'Rafael Almeida',
           'ACTIVE',
           'STUDENT',
           '11932109876',
           'https://example.com/images/rafael_almeida.jpg',
           NOW(),
           NOW()
       );

-- Insert 18
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           '1b0610f6-d820-4b7d-964f-77d60ad36221',
           'beatriz.santos',
           'beatriz.santos@outlook.com',
           'B3@tr1z_S@nt0s',
           'Beatriz Santos',
           'ACTIVE',
           'STUDENT',
           '11921098765',
           'https://example.com/images/beatriz_santos.gif',
           NOW(),
           NOW()
       );

-- Insert 19
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           'de292c74-e047-4a1f-849b-a6a7e709e7d2',
           'carlos.lima',
           'carlos.lima@gmail.com',
           'C@rl0s_L1m@',
           'Carlos Lima',
           'ACTIVE',
           'STUDENT',
           '11910987654',
           'https://example.com/images/carlos_lima.png',
           NOW(),
           NOW()
       );

-- Insert 20
INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES (
           'ebfcacee-e01a-4971-bea4-994b1d45136c',
           'amanda.rodrigues',
           'amanda.rodrigues@yahoo.com',
           '@m@nd@_R0dr1gu3s',
           'Amanda Rodrigues',
           'ACTIVE',
           'STUDENT',
           '11900987654',
           'https://example.com/images/amanda_rodrigues.jpg',
           NOW(),
           NOW()
       );

------------------------------------------------------------------------------------------------------------------------------
--------------------------------   Cadastrar cinco alunos no curso 'Full Stack Development'   --------------------------------
------------------------------------------------------------------------------------------------------------------------------

-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), 'abcdef12-3456-7890-abcd-ef1234567890', 'ebfcacee-e01a-4971-bea4-994b1d45136c');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), 'abcdef12-3456-7890-abcd-ef1234567890', 'de292c74-e047-4a1f-849b-a6a7e709e7d2');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), 'abcdef12-3456-7890-abcd-ef1234567890', '1b0610f6-d820-4b7d-964f-77d60ad36221');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), 'abcdef12-3456-7890-abcd-ef1234567890', 'db384f7c-94a8-4a93-8659-fcbf0354c042');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), 'abcdef12-3456-7890-abcd-ef1234567890', 'f8528bf4-4c39-40b6-8195-3964830ad336');
--
-- ------------------------------------------------------------------------------------------------------------------------------
-- ----------------------------  Cadastrar cinco alunos   'Quality Assurance Master Course'   -----------------------------------
-- ------------------------------------------------------------------------------------------------------------------------------
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '605b5e70-3511-4727-896e-6a54711adb1d', 'c06071ee-c2f4-4ed6-a77b-0e9337ae6651');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '605b5e70-3511-4727-896e-6a54711adb1d', '0c82de28-d528-4043-a955-f0a1a03ef2a8');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '605b5e70-3511-4727-896e-6a54711adb1d', '9bc86cdb-4dec-4ee2-96ba-2abda5e7bc58');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '605b5e70-3511-4727-896e-6a54711adb1d', 'b595f4cf-164d-4f7e-ba3b-470e830f3594');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '605b5e70-3511-4727-896e-6a54711adb1d', '2291fdc7-3c3f-47a7-8fa1-eae75045e2a2');
--
-- ------------------------------------------------------------------------------------------------------------------------------
-- ------------------------------  Cadastrar três alunos 'DevOps Engineering Professional'   ------------------------------------
-- ------------------------------------------------------------------------------------------------------------------------------
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '9ea7ad8e-8086-42f4-b042-7f5ce587c4a0', 'e1b6f1b8-c25d-40a1-9460-8c510cc478fa');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '9ea7ad8e-8086-42f4-b042-7f5ce587c4a0', '2d93a8c1-1a34-4a06-bf1e-7f95f2252883');
--
-- INSERT INTO tb_users_courses (id, course_id, user_user_id)
-- VALUES (gen_random_uuid(), '9ea7ad8e-8086-42f4-b042-7f5ce587c4a0', '8ba18953-9093-45b0-9509-d4cbe5806409');
--
--
-- ----------------   OS SCRIPTS ABAIXO DEVEM SER OS MESMOS VALORES PRESENTE NA TABELA DE ASSOCIAÇÃO USER COURSE EM COURSE   --------------------
--
-- ------------------------------------------------------------------------------------------------------------------------------------------------
-- ------------------------------ Pedro Henrique  'e1b6f1b8-c25d-40a1-9460-8c510cc478fa' está inscritos nos cursos: -------------------------------
-- ------------------------------------------------------------------------------------------------------------------------------------------------
--
-- -------------------------------------------------    Full Stack Development   ------------------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), 'e1b6f1b8-c25d-40a1-9460-8c510cc478fa', 'abcdef12-3456-7890-abcd-ef1234567890');
--
-- ------------------------------------------------   Quality Assurance Master Course   -----------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), 'e1b6f1b8-c25d-40a1-9460-8c510cc478fa', '605b5e70-3511-4727-896e-6a54711adb1d');
--
-- ------------------------------------------------   DevOps Engineering Professional   -----------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), 'e1b6f1b8-c25d-40a1-9460-8c510cc478fa', '9ea7ad8e-8086-42f4-b042-7f5ce587c4a0');
--
-- ------------------------------------------------   Node.js Advanced Development   --------------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), 'e1b6f1b8-c25d-40a1-9460-8c510cc478fa', '98765432-9876-4321-abcd-123456789abc');
--
--
-- ------------------------------------------------------------------------------------------------------------------------------------------------
-- ---------------------------- Gabriel Oliveira  '2d93a8c1-1a34-4a06-bf1e-7f95f2252883' está inscritos nos cursos: -------------------------------
-- ------------------------------------------------------------------------------------------------------------------------------------------------
--
-- -------------------------------------------------    Full Stack Development   ------------------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), '2d93a8c1-1a34-4a06-bf1e-7f95f2252883', 'abcdef12-3456-7890-abcd-ef1234567890');
--
-- ------------------------------------------------   Quality Assurance Master Course   -----------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), '2d93a8c1-1a34-4a06-bf1e-7f95f2252883', '605b5e70-3511-4727-896e-6a54711adb1d');
--
-- ------------------------------------------------   DevOps Engineering Professional   -----------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), '2d93a8c1-1a34-4a06-bf1e-7f95f2252883', '9ea7ad8e-8086-42f4-b042-7f5ce587c4a0');
--
--
-- ------------------------------------------------------------------------------------------------------------------------------------------------
-- ---------------------------  Marcos Rodrigues  '8ba18953-9093-45b0-9509-d4cbe5806409' está inscritos nos cursos:  ------------------------------
-- ------------------------------------------------------------------------------------------------------------------------------------------------
--
-- -------------------------------------------------    Full Stack Development   ------------------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), '8ba18953-9093-45b0-9509-d4cbe5806409', 'abcdef12-3456-7890-abcd-ef1234567890');
--
-- -------------------------------------------------   Product Owner Fundamentals   ---------------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), '8ba18953-9093-45b0-9509-d4cbe5806409', '7f07fa21-9f88-45f3-8603-0d811703825d');
--
-- --------------------------------------------------   GitHub Essential Training   ---------------------------------------------------------------
-- INSERT INTO tb_users_courses (id, user_user_id, course_id)
-- values (gen_random_uuid(), '8ba18953-9093-45b0-9509-d4cbe5806409', 'd021eb9a-5354-4dbd-ac92-983b5ae85ec6');

INSERT INTO tb_roles (role_name)
INSERT INTO tb_roles (role_name)
VALUES ('ROLE_USER'), ('ROLE_STUDENT'), ('ROLE_ADMIN'), ('ROLE_INSTRUCTOR');