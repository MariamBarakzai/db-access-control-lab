# DB Access Control Lab

A small Java + JDBC project that shows how database access control works in MariaDB: users, roles, privileges, views and stored procedures. A program logs in as different users and prints a permission matrix that shows who may do what.

## Roles

| User | Role | What the role allows |
|---|---|---|
| `anna_kunde` | `role_kunde` | Read the view `v_konto_kunde` (no credit limit) |
| `eva_kassier` | `role_kassier` | Read the table `konto`, run the procedure `ueberweisen`, inherits `role_kunde` |
| `tom_admin` | `role_admin` | All privileges on `bank_access` |

## Permission matrix

```
Aktion            anna_kunde            eva_kassier           tom_admin             
------------------------------------------------------------------------------------
SELECT View       erlaubt               erlaubt               erlaubt               
SELECT Tabelle    verweigert (1142)     erlaubt               erlaubt               
UPDATE saldo      verweigert (1142)     verweigert (1142)     erlaubt               
INSERT            verweigert (1142)     verweigert (1142)     erlaubt               
DELETE            verweigert (1142)     verweigert (1142)     erlaubt               
CALL ueberweisen  verweigert (1370)     erlaubt               erlaubt               
CREATE TABLE      verweigert (1142)     verweigert (1142)     erlaubt               

Process finished with exit code 0
```

## What it demonstrates

- **RBAC:** Privileges go to roles, roles go to users.
- **Least privilege:** The cashier cannot change balances directly. Money moves only through the procedure `ueberweisen`.
- **Views as protection:** The customer sees accounts through a view that hides the column `kreditlimit`.
- **`EXECUTE` privilege:** The procedure runs with `SQL SECURITY DEFINER`, so it works with the privileges of its creator.
- **Role inheritance:** `GRANT role_kunde TO role_kassier` gives the cashier all customer privileges.
- **Error codes:** 1142 (no privilege on table), 1370 (no `EXECUTE` privilege on routine).
- **Transactions:** Each test action runs in a transaction that is rolled back, so the data stays unchanged.

## Tech stack

- Java 21, Maven
- JDBC with the MariaDB driver
- MariaDB (InnoDB)

## Setup

1. Start MariaDB (for example with XAMPP).
2. Run the setup script as the database administrator:
   ```
   mysql -u root -p < sql/01_setup.sql
   ```
   It creates the database `bank_access`, the view, the procedure, three roles and three users.
3. Open the Maven project and run `Main`.

The connection URL can be changed with the environment variable `DB_URL`. The passwords in `sql/01_setup.sql` and `Main.java` are demo values for a local practice database and must never be used in a real system.

## Author

Mariam Barakzai, student of computer science (HTL).