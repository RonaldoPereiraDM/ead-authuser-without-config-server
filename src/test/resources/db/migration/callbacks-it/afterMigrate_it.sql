DELETE FROM tb_users;

INSERT INTO tb_users (user_id, user_name, email, password, full_name, user_status, user_type, phone_number, image_url, creation_date, last_update_date)
VALUES
-- 1
(
    '55d956b5-0ca0-450f-b6da-a9f7476c62c3',
    'joao.silva',
    'joao.silva@gmail.com',
    '{bcrypt}$2a$10$AmKzf.LiQDUrz6Eqw4C4ne4CpPbqJNxHPnCSnau4P1h4w.dCuM3Iq',
    'João da Silva',
    'ACTIVE',
    'ADMIN',
    '11987654321',
    'https://example.com/images/joao_silva.jpg',
    NOW(),
    NOW()
),
-- 2
(
    '0c9521d0-69de-467c-a588-031e3db33263',
    'maria.souza',
    'maria.souza@outlook.com',
    '{bcrypt}$2a$10$3vr3HMh4Gigyz3bc1YkP9OlALVxHSevfch..hgE8AykjrPxoeg0Y.',
    'Maria Souza',
    'BLOCKED',
    'USER',
    '11912345678',
    'https://example.com/images/maria_souza.png',
    NOW(),
    NOW()
),
-- 3
(
    'e1b6f1b8-c25d-40a1-9460-8c510cc478fa',
    'pedro.henrique',
    'pedro.henrique@yahoo.com',
    '{bcrypt}$2a$10$EkIQRYM2f9b1.SCICpsJxeiTFDlZZNCKoS0/RTbaU3btCbVOFTlny',
    'Pedro Henrique',
    'ACTIVE',
    'STUDENT',
    '11998765432',
    'https://example.com/images/pedro_henrique.gif',
    NOW(),
    NOW()
),
-- 4
(
    'e4258f17-4259-4df6-810a-967025175fd8',
    'ana.julia',
    'ana.julia@gmail.com',
    '{bcrypt}$2a$10$/j2mLJJoZ3VcHjtcO2gSIO.PcYmyXYESMNLmS5GFbaX3hUcbKJYHC',
    'Ana Julia',
    'ACTIVE',
    'INSTRUCTOR',
    '11956789012',
    'https://example.com/images/ana_julia.jpeg',
    NOW(),
    NOW()
),
-- 5
(
    'cb145ce3-011f-49f6-beb4-4f28da3518a4',
    'carlos.alberto',
    'carlos.alberto@outlook.com',
    '{bcrypt}$2a$10$ls3Mz9NhgtSCI4d0rnIcM.0vKr1ybBZoSZXWYGZOIkAlYADjLlK9a',
    'Carlos Alberto',
    'BLOCKED',
    'ADMIN',
    '11978901234',
    'https://example.com/images/carlos_alberto.png',
    NOW(),
    NOW()
),
-- 6
(
    '8d9c89a5-6e67-4814-82aa-d1d5d57af502',
    'isabela.martins',
    'isabela.martins@yahoo.com',
    '{bcrypt}$2a$10$oK51Vcxeat33smaXkqUO9.9z/WkAovmWtQeoGjjsMurgs8el3wXDm',
    'Isabela Martins',
    'ACTIVE',
    'USER',
    '11987654321',
    'https://example.com/images/isabela_martins.jpg',
    NOW(),
    NOW()
),
-- 7
(
    '2d93a8c1-1a34-4a06-bf1e-7f95f2252883',
    'gabriel.oliveira',
    'gabriel.oliveira@gmail.com',
    '{bcrypt}$2a$10$u8HAFOSJiG/Syh91/cDdsu5yvvJK7rCoPlH84iosh0T4Xrwe4yNlq',
    'Gabriel Oliveira',
    'ACTIVE',
    'STUDENT',
    '11912345678',
    'https://example.com/images/gabriel_oliveira.png',
    NOW(),
    NOW()
),
-- 8
(
    'f5b167c5-f207-468a-a933-68fc6a86122a',
    'fernanda.santos',
    'fernanda.santos@outlook.com',
    '{bcrypt}$2a$10$LvZZte1QonVJKT.ynwVik.1cSKHZeMmcDEso7f2O2g58CC00pgawC',
    'Fernanda Santos',
    'ACTIVE',
    'INSTRUCTOR',
    '11998765432',
    'https://example.com/images/fernanda_santos.gif',
    NOW(),
    NOW()
),
-- 9
(
    'c3792198-01b1-43ec-8fd0-76c0a3633523',
    'julia.ferreira',
    'julia.ferreira@yahoo.com',
    '{bcrypt}$2a$10$RdopjvDHg9oc3YDrYwX6yeP6enSox.dv3dCAYdBuM1QkJZBxHc/TO',
    'Julia Ferreira',
    'ACTIVE',
    'USER',
    '11956789012',
    'https://example.com/images/julia_ferreira.jpeg',
    NOW(),
    NOW()
),
--10
(
    '8ba18953-9093-45b0-9509-d4cbe5806409',
    'marcos.rodrigues',
    'marcos.rodrigues@gmail.com',
    '{bcrypt}$2a$10$2jv48.VLmDSoasfLANvKFOHWIqdNfTVA6E9DCbtJids7TH9y6VdJq',
    'Marcos Rodrigues',
    'ACTIVE',
    'STUDENT',
    '11978901234',
    'https://example.com/images/marcos_rodrigues.png',
    NOW(),
    NOW()
),
-- 11
(
    '66d95ac3-2e75-4fee-9a6f-515d49f8caed',
    'carlos.silva',
    'carlos.silva@outlook.com',
    '{bcrypt}$2a$10$RiL1.Ay6Dh53pTdwA.ftKe6Eyp/3jFqwuDUxOsqDQ95IMcez0VhGi',
    'Carlos Silva',
    'BLOCKED',
    'INSTRUCTOR',
    '11998765432',
    'https://example.com/images/carlos_silva.gif',
    NOW(),
    NOW()
),

-----------------------------------------  APENAS USUÁRIOS ESTUDANTES  -----------------------------------------
--12
(
    '2291fdc7-3c3f-47a7-8fa1-eae75045e2a2',
    'maria.eduarda',
    'maria.eduarda@yahoo.com',
    '{bcrypt}$2a$10$bXTqEydlmQlxJ45Fh1QIWuS1LQ2JcJNomgEwf9Fpr9e3y7u83TjVi',
    'Maria Eduarda',
    'ACTIVE',
    'STUDENT',
    '11998765432',
    'https://example.com/images/maria_eduarda.gif',
    NOW(),
    NOW()
),
--13
(
    'b595f4cf-164d-4f7e-ba3b-470e830f3594',
    'maria.silva',
    'maria.silva@gmail.com',
    '{bcrypt}$2a$10$ABI/SsM2K5uWVhA9uxpupOWuicAthlRf.6.74SNmLjOKV7.LeFvZu',
    'Maria Silva',
    'ACTIVE',
    'STUDENT',
    '11987654321',
    'https://example.com/images/maria_silva.jpg',
    NOW(),
    NOW()
),
--14
(
    '9bc86cdb-4dec-4ee2-96ba-2abda5e7bc58',
    'joao.santos',
    'joao.santos@hotmail.com',
    '{bcrypt}$2a$10$Sd9MZccE/i0zJoXtveqdJezheVRf9Wj4IMTRPk.ec725gs8cX60F2',
    'João Santos',
    'ACTIVE',
    'STUDENT',
    '11976543210',
    'https://example.com/images/joao_santos.png',
    NOW(),
    NOW()
),
--15
(
    '0c82de28-d528-4043-a955-f0a1a03ef2a8',
    'ana.oliveira',
    'ana.oliveira@outlook.com',
    '{bcrypt}$2a$10$vlo/Mc2w3D3piZV8X5IRZeKWTZKENls8owxK1awgiNQYpw4PeoL9K',
    'Ana Oliveira',
    'ACTIVE',
    'STUDENT',
    '11965432109',
    'https://example.com/images/ana_oliveira.jpg',
    NOW(),
    NOW()
),
--16
(
    'c06071ee-c2f4-4ed6-a77b-0e9337ae6651',
    'lucas.ferreira',
    'lucas.ferreira@gmail.com',
    '{bcrypt}$2a$10$jEGWxhKN7OXHZp10gTIlue.RZ.p4yXIJ/ztsCK4.z8OWUCv7qaikm',
    'Lucas Ferreira',
    'ACTIVE',
    'STUDENT',
    '11954321098',
    'https://example.com/images/lucas_ferreira.gif',
    NOW(),
    NOW()
),
-- 17
(
    'f8528bf4-4c39-40b6-8195-3964830ad336',
    'julia.costa',
    'julia.costa@yahoo.com',
    '{bcrypt}$2a$10$vnQ7tVP3XHcs0PCadlvdZOz7CufbsVKE9ecQgUqiYb2ohAItjfXre',
    'Julia Costa',
    'ACTIVE',
    'STUDENT',
    '11943210987',
    'https://example.com/images/julia_costa.png',
    NOW(),
    NOW()
),
-- 18
(
    'db384f7c-94a8-4a93-8659-fcbf0354c042',
    'rafael.almeida',
    'rafael.almeida@hotmail.com',
    '{bcrypt}$2a$10$Lzk9Jtque/j2b6T10BluO.JmR1UnWsaOaS62RWVmPbklnWwkrOE.K',
    'Rafael Almeida',
    'ACTIVE',
    'STUDENT',
    '11932109876',
    'https://example.com/images/rafael_almeida.jpg',
    NOW(),
    NOW()
),
-- 19
(
    '1b0610f6-d820-4b7d-964f-77d60ad36221',
    'beatriz.santos',
    'beatriz.santos@outlook.com',
    '{bcrypt}$2a$10$QFz0QaxqnSovHIvhKPmFZuz8RvXrQTwRIv4TfsWcqXpvtR1BsQtqq',
    'Beatriz Santos',
    'ACTIVE',
    'STUDENT',
    '11921098765',
    'https://example.com/images/beatriz_santos.gif',
    NOW(),
    NOW()
),
--20
(
    'de292c74-e047-4a1f-849b-a6a7e709e7d2',
    'carlos.lima',
    'carlos.lima@gmail.com',
    '{bcrypt}$2a$10$60zYwFJRI5qQMCKhseVk2uCsmOBXqLHTi.YLN0uFP1Kw.ayQfNZFu',
    'Carlos Lima',
    'ACTIVE',
    'STUDENT',
    '11910987654',
    'https://example.com/images/carlos_lima.png',
    NOW(),
    NOW()
),

-- 21
(
    'ebfcacee-e01a-4971-bea4-994b1d45136c',
    'amanda.rodrigues',
    'amanda.rodrigues@yahoo.com',
    '{bcrypt}$2a$10$YOlAl4z8eqY8igv8HkXBiesFnEpG9gWvP2.qp8zB83ztCgC.X8lAS',
    'Amanda Rodrigues',
    'ACTIVE',
    'STUDENT',
    '11900987654',
    'https://example.com/images/amanda_rodrigues.jpg',
    NOW(),
    NOW()
),
-- 20
(
    '546f8857-1938-4c6c-934c-da689c522680',
    'vladimir.putin',
    'vladimir.putin@gmail.com',
    '{bcrypt}$2a$10$aT.n.gD/aUzu/ZJbZyKGK.tkNZt1OwxpKi45OdRGZRfeV0ebyMb6S',
    'Vladimir Putin',
    'ACTIVE',
    'USER',
    '11987654321',
    'https://example.com/images/joao_silva.jpg',
    NOW(),
    NOW()
),
-- 22  usuário para subscrever em um curso como instrutor
(
    'a2d893b2-6662-4e10-b22c-6b6b823c68fb',
    'volodymyr.zelenskyy',
    'volodymyr.zelenskyy@gmail.com',
    '{bcrypt}$2a$10$DJBoq/rD4BimbwaZilelFu.QLJiy1VBkoa29vZClyPLVRxyVQLxXK',
    'Volodymyr Zelenskyy',
    'ACTIVE',
    'USER',
    '11987654321',
    'https://example.com/images/joao_silva.jpg',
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

DELETE FROM tb_roles;
INSERT INTO tb_roles (role_id, role_name)
VALUES ('f54cc432-b9c9-4775-adbd-2982240dcadf' ,'ROLE_USER'),
       ('8de5a6f7-3321-44ad-9212-125069e02e2c' ,'ROLE_STUDENT'),
       ('6ec483c9-47c5-4a83-9a9c-f8052fb94aa4' ,'ROLE_ADMIN'),
       ('69566e2d-9e0e-46d2-865f-2e3f3135ebbc' ,'ROLE_INSTRUCTOR');

DELETE FROM tb_users_roles;
INSERT INTO tb_users_roles (user_id, role_id)
VALUES ('e1b6f1b8-c25d-40a1-9460-8c510cc478fa', '8de5a6f7-3321-44ad-9212-125069e02e2c'),
       ('55d956b5-0ca0-450f-b6da-a9f7476c62c3', '6ec483c9-47c5-4a83-9a9c-f8052fb94aa4'),
       ('e4258f17-4259-4df6-810a-967025175fd8', '69566e2d-9e0e-46d2-865f-2e3f3135ebbc'),
       --user vladimir.putin é user, instrutor e admin
       ('546f8857-1938-4c6c-934c-da689c522680', 'f54cc432-b9c9-4775-adbd-2982240dcadf'),
       ('546f8857-1938-4c6c-934c-da689c522680', '6ec483c9-47c5-4a83-9a9c-f8052fb94aa4'),
       ('546f8857-1938-4c6c-934c-da689c522680', '69566e2d-9e0e-46d2-865f-2e3f3135ebbc'),
        --user ana.julia as user and instructor
       ('e4258f17-4259-4df6-810a-967025175fd8', 'f54cc432-b9c9-4775-adbd-2982240dcadf'),
       ('e4258f17-4259-4df6-810a-967025175fd8', '69566e2d-9e0e-46d2-865f-2e3f3135ebbc'),

       ('c3792198-01b1-43ec-8fd0-76c0a3633523', 'f54cc432-b9c9-4775-adbd-2982240dcadf'),

       -- Para o teste integrado de PaymentEventListener
       ('ebfcacee-e01a-4971-bea4-994b1d45136c', 'f54cc432-b9c9-4775-adbd-2982240dcadf'),
       ('ebfcacee-e01a-4971-bea4-994b1d45136c', '8de5a6f7-3321-44ad-9212-125069e02e2c');