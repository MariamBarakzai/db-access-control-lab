DROP DATABASE IF EXISTS bank_access;
DROP USER IF EXISTS 'anna_kunde'@'localhost', 'eva_kassier'@'localhost', 'tom_admin'@'localhost';
DROP ROLE IF EXISTS role_kunde, role_kassier, role_admin;

CREATE DATABASE bank_access DEFAULT CHARACTER SET utf8mb4;
USE bank_access;

CREATE TABLE konto (
  ktonr       INT PRIMARY KEY,
  inhaber     VARCHAR(50) NOT NULL,
  saldo       DECIMAL(10,2) NOT NULL CHECK (saldo >= 0),
  kreditlimit DECIMAL(10,2) NOT NULL DEFAULT 0
) ENGINE=InnoDB;

INSERT INTO konto (ktonr, inhaber, saldo, kreditlimit) VALUES
  (1, 'Max Muster', 1000.00, 500.00),
  (2, 'Anna Kunde',  500.00, 200.00);

-- View ohne das vertrauliche Kreditlimit
CREATE VIEW v_konto_kunde AS
  SELECT ktonr, inhaber, saldo FROM konto;

-- Prozedur: kontrollierte Überweisung
DELIMITER //
CREATE PROCEDURE ueberweisen(IN p_von INT, IN p_nach INT, IN p_betrag DECIMAL(10,2))
SQL SECURITY DEFINER
BEGIN
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF p_betrag <= 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Betrag muss groesser als 0 sein';
  END IF;

  START TRANSACTION;
  UPDATE konto SET saldo = saldo - p_betrag WHERE ktonr = p_von;
  UPDATE konto SET saldo = saldo + p_betrag WHERE ktonr = p_nach;
  COMMIT;
END //
DELIMITER ;

-- Rollen
CREATE ROLE role_kunde;
CREATE ROLE role_kassier;
CREATE ROLE role_admin;

GRANT SELECT ON bank_access.v_konto_kunde TO role_kunde;

GRANT SELECT ON bank_access.konto TO role_kassier;
GRANT EXECUTE ON PROCEDURE bank_access.ueberweisen TO role_kassier;
GRANT role_kunde TO role_kassier;

GRANT ALL PRIVILEGES ON bank_access.* TO role_admin;

-- Benutzer
CREATE USER 'anna_kunde'@'localhost'  IDENTIFIED BY 'kunde123';
CREATE USER 'eva_kassier'@'localhost' IDENTIFIED BY 'kassier123';
CREATE USER 'tom_admin'@'localhost'   IDENTIFIED BY 'admin123';

GRANT role_kunde   TO 'anna_kunde'@'localhost';
GRANT role_kassier TO 'eva_kassier'@'localhost';
GRANT role_admin   TO 'tom_admin'@'localhost';

SET DEFAULT ROLE role_kunde   FOR 'anna_kunde'@'localhost';
SET DEFAULT ROLE role_kassier FOR 'eva_kassier'@'localhost';
SET DEFAULT ROLE role_admin   FOR 'tom_admin'@'localhost';