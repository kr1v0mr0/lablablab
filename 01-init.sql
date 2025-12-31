-- создаём приложение-юзера и даём права (выполнится при первом инициале)
CREATE USER IF NOT EXISTS points_app WITH PASSWORD 'points_pass';
CREATE DATABASE IF NOT EXISTS pointsdb;
GRANT CONNECT ON DATABASE pointsdb TO points_app;

-- подключаемся к pointsdb и даём права на public
\connect pointsdb
GRANT USAGE ON SCHEMA public TO points_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO points_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO points_app;