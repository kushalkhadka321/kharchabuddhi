CREATE DATABASE IF NOT EXISTS smartspend_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'smartspend_user'@'localhost' IDENTIFIED BY 'CHANGE_ME';

GRANT ALL PRIVILEGES ON smartspend_db.* TO 'smartspend_user'@'localhost';

FLUSH PRIVILEGES;