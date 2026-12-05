-- the application's own database ('demo') is the POSTGRES_DB; the two other embedded engines
-- get one each, because two engines of the same family must not share tables
CREATE DATABASE cibseven OWNER demo;
CREATE DATABASE operaton OWNER demo;
