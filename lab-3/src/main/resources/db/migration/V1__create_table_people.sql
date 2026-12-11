CREATE TABLE people
(
    id       SERIAL PRIMARY KEY,
    username VARCHAR(256) NOT NULL UNIQUE,
    age      INT NOT NULL
);