-- Local PostgreSQL bootstrap for who-kawa (optional; Docker compose uses env defaults)
CREATE USER who_kawa WITH PASSWORD 'who_kawa';
CREATE DATABASE who_kawa OWNER who_kawa;
GRANT ALL PRIVILEGES ON DATABASE who_kawa TO who_kawa;
