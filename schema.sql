-- Base de datos de ejemplo para probar el componente
-- Ejecutar como root:  mysql -u root -p < schema.sql
CREATE DATABASE IF NOT EXISTS logins CHARACTER SET utf8mb4;
USE logins;

CREATE TABLE IF NOT EXISTS users (
    user_name     VARCHAR(50)  NOT NULL PRIMARY KEY,
    user_password VARCHAR(100) NOT NULL
);

INSERT IGNORE INTO users VALUES ('admin', 'admin');

-- Usuario de MySQL para la aplicación (cambiar la contraseña si se quiere)
CREATE USER IF NOT EXISTS 'loginapp'@'localhost' IDENTIFIED BY 'loginapp';
GRANT SELECT, INSERT ON logins.* TO 'loginapp'@'localhost';
FLUSH PRIVILEGES;
