CREATE TABLE people
(
    id       uuid PRIMARY KEY,
    username VARCHAR(256) NOT NULL UNIQUE,
    age      INT NOT NULL
);