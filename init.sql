CREATE SCHEMA IF NOT EXISTS "ead-authuser-v2";
--sem essa configuração abaixo o flyway nao conseguira executar no squema correto.
ALTER DATABASE "ead-authuser-v2" SET search_path TO "ead-authuser-v2";