-- =====================================================================
-- 00_create_database.sql
-- Run this as a PostgreSQL superuser (e.g. `postgres`) to provision
-- the database and a dedicated application role.
--
-- Usage:
--   psql -U postgres -f 00_create_database.sql
-- =====================================================================

-- Create a dedicated application role (skip if you already have one)
DO
$$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'college_admin') THEN
        CREATE ROLE college_admin WITH LOGIN PASSWORD 'college_admin_pass';
    END IF;
END
$$;

-- Create the database owned by that role
SELECT 'CREATE DATABASE college_management_db OWNER college_admin'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'college_management_db')
\gexec

GRANT ALL PRIVILEGES ON DATABASE college_management_db TO college_admin;
