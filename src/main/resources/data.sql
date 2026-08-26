-- =========================================================
-- GamesUP - Script de création des tables + données de test
-- Dialecte : H2 (base embarquée, compatible avec H2Dialect)
-- =========================================================
-- A executer via spring.sql.init.mode=always + data.sql,
-- ou directement dans la console H2 (/h2-console)
-- =========================================================

DROP TABLE IF EXISTS Purchase_item;
DROP TABLE IF EXISTS Purchase;
DROP TABLE IF EXISTS Advice;
DROP TABLE IF EXISTS wishlist_games;
DROP TABLE IF EXISTS Users;
DROP TABLE IF EXISTS Wishlist;
DROP TABLE IF EXISTS Game;
DROP TABLE IF EXISTS Author;
DROP TABLE IF EXISTS Publisher;

-- =========================================================
-- CREATE TABLE
-- =========================================================

CREATE TABLE Author (
    id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(255)
);

CREATE TABLE Publisher (
    id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(255)
);

CREATE TABLE Game (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(255),
    author_id    BIGINT,
    genre        VARCHAR(20) CHECK (genre IN ('FAMMILLY', 'ADULT', 'KIDS')),
    category     VARCHAR(255),
    publisher_id BIGINT,
    nb_in_stock    BIGINT,
    price        DOUBLE,
    CONSTRAINT fk_game_author FOREIGN KEY (author_id) REFERENCES Author (id),
    CONSTRAINT fk_game_publisher FOREIGN KEY (publisher_id) REFERENCES Publisher (id)
);

CREATE TABLE Wishlist (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_date DATE,
    updated_date DATE
);

CREATE TABLE Users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    firstname   VARCHAR(255),
    lastname    VARCHAR(255),
    email       VARCHAR(255) UNIQUE,
    password    VARCHAR(255),
    created_date DATE,
    updated_date DATE,
    role        VARCHAR(20) CHECK (role IN ('CLIENT', 'ADMIN')),
    wishlist_id BIGINT,
    deleted     BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_user_wishlist FOREIGN KEY (wishlist_id) REFERENCES Wishlist (id)
);

CREATE TABLE wishlist_games (
    wishlist_id BIGINT NOT NULL,
    game_id     BIGINT NOT NULL,
    PRIMARY KEY (wishlist_id, game_id),
    CONSTRAINT fk_wg_wishlist FOREIGN KEY (wishlist_id) REFERENCES Wishlist (id),
    CONSTRAINT fk_wg_game FOREIGN KEY (game_id) REFERENCES Game (id)
);

CREATE TABLE Advice (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    note        INT CHECK (note BETWEEN 1 AND 5),
    comment     VARCHAR(1000),
    created_date DATE,
    user_id     BIGINT,
    game_id     BIGINT,
    CONSTRAINT fk_advice_user FOREIGN KEY (user_id) REFERENCES Users (id),
    CONSTRAINT fk_advice_game FOREIGN KEY (game_id) REFERENCES Game (id)
);

CREATE TABLE Purchase (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    date       DATE,
    status     VARCHAR(20) CHECK (status IN ('PREPARATION', 'DELIVERING', 'DELIVERED')),
    paid       BOOLEAN DEFAULT FALSE,
    total_price DOUBLE,
    user_id    BIGINT,
    archived   BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_purchase_user FOREIGN KEY (user_id) REFERENCES Users (id)
);

CREATE TABLE Purchase_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    quantity    INT,
    unit_price   DOUBLE,
    purchase_id BIGINT,
    game_id     BIGINT,
    CONSTRAINT fk_pi_purchase FOREIGN KEY (purchase_id) REFERENCES Purchase (id),
    CONSTRAINT fk_pi_game FOREIGN KEY (game_id) REFERENCES Game (id)
);

-- =========================================================
-- INSERT - Données de test
-- =========================================================

-- Author
INSERT INTO Author (id, nom) VALUES
(1, 'Hideo Kojima'),
(2, 'Shigeru Miyamoto'),
(3, 'Amy Hennig'),
(4, 'Uwe Boll Studio');
ALTER TABLE Author ALTER COLUMN id RESTART WITH 5;

-- Publisher
INSERT INTO Publisher (id, nom) VALUES
(1, 'Nintendo'),
(2, 'Sony Interactive Entertainment'),
(3, 'Ubisoft'),
(4, 'Electronic Arts');
ALTER TABLE Publisher ALTER COLUMN id RESTART WITH 5;

-- Game
INSERT INTO Game (id, name, author_id, genre, category, publisher_id, nb_in_stock, price) VALUES
(1, 'Death Stranding',        1, 'ADULT',    'Action-Aventure', 2, 25, 59.99),
(2, 'Super Mario Odyssey',    2, 'FAMMILLY', 'Plateforme',      1, 40, 49.99),
(3, 'Uncharted 4',            3, 'ADULT',    'Aventure',        2, 15, 39.99),
(4, 'Just Dance 2024',        4, 'KIDS',     'Rythme',          3, 60, 29.99),
(5, 'FIFA 25',                4, 'FAMMILLY', 'Sport',           4, 30, 69.99),
(6, 'Animal Crossing',        2, 'KIDS',     'Simulation',      1, 20, 44.99);
ALTER TABLE Game ALTER COLUMN id RESTART WITH 7;

-- Wishlist (une par utilisateur qui en a une)
INSERT INTO Wishlist (id, created_date, updated_date) VALUES
(1, '2026-01-10', '2026-02-01'),
(2, '2026-03-05', '2026-03-05');
ALTER TABLE Wishlist ALTER COLUMN id RESTART WITH 3;

-- User
-- password dummy1234
INSERT INTO Users (id, firstname, lastname, email, password, created_date, updated_date, role, wishlist_id, deleted) VALUES
(1, 'Alice',   'Martin',  'alice.martin@mail.com',  '$2a$10$LkDZjQUDCVrNMqX0DvNqVuVgaln7ApkqsVbbiF4Ei6jzmw1WVMh7C', '2025-11-01', '2026-01-15', 'CLIENT', 1,    FALSE),
(2, 'Bob',     'Durand',  'bob.durand@mail.com',    '$2a$10$LkDZjQUDCVrNMqX0DvNqVuVgaln7ApkqsVbbiF4Ei6jzmw1WVMh7C', '2025-12-12', '2026-02-20', 'CLIENT', 2,    FALSE),
(3, 'Claire',  'Petit',   'claire.petit@mail.com',  '$2a$10$LkDZjQUDCVrNMqX0DvNqVuVgaln7ApkqsVbbiF4Ei6jzmw1WVMh7C', '2026-01-05', '2026-01-05', 'CLIENT', NULL, FALSE),
(4, 'David',   'Admin',   'david.admin@mail.com',   '$2a$10$LkDZjQUDCVrNMqX0DvNqVuVgaln7ApkqsVbbiF4Ei6jzmw1WVMh7C', '2025-06-01', '2026-01-01', 'ADMIN',  NULL, FALSE);
ALTER TABLE Users ALTER COLUMN id RESTART WITH 5;

-- wishlist_games (contenu des wishlists)
INSERT INTO wishlist_games (wishlist_id, game_id) VALUES
(1, 3),
(1, 5),
(2, 2),
(2, 6);

-- Advice
INSERT INTO Advice (id, note, comment, created_date, user_id, game_id) VALUES
(1, 5, 'Une experience inoubliable, scenario incroyable.', '2026-01-20', 1, 1),
(2, 4, 'Tres bon jeu pour toute la famille.',               '2026-02-25', 2, 2),
(3, 3, 'Sympa mais un peu court.',                           '2026-01-10', 3, 3),
(4, 5, 'Parfait pour jouer avec les enfants.',                '2026-03-01', 1, 4);
ALTER TABLE Advice ALTER COLUMN id RESTART WITH 5;

-- Purchase
INSERT INTO Purchase (id, date, status, paid, total_price, user_id, archived) VALUES
(1, '2026-01-18', 'DELIVERED',   TRUE,  99.98, 1, TRUE),
(2, '2026-02-22', 'DELIVERING',  TRUE,  49.99, 2, FALSE),
(3, '2026-03-10', 'PREPARATION', FALSE, 69.99, 3, FALSE);
ALTER TABLE Purchase ALTER COLUMN id RESTART WITH 4;

-- PurchaseItem
INSERT INTO Purchase_item (id, quantity, unit_price, purchase_id, game_id) VALUES
(1, 1, 59.99, 1, 1),
(2, 1, 39.99, 1, 3),
(3, 1, 49.99, 2, 2),
(4, 1, 69.99, 3, 5);
ALTER TABLE Purchase_item ALTER COLUMN id RESTART WITH 5;
