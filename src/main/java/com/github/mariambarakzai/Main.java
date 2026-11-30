package com.github.mariambarakzai;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class Main {

    record Login(String user, String password) {
    }

    record Aktion(String name, String sql) {
    }

    static final List<Login> LOGINS = List.of(
            new Login("anna_kunde", "kunde123"),
            new Login("eva_kassier", "kassier123"),
            new Login("tom_admin", "admin123"));

    static final List<Aktion> AKTIONEN = List.of(
            new Aktion("SELECT View", "SELECT * FROM v_konto_kunde"),
            new Aktion("SELECT Tabelle", "SELECT * FROM konto"),
            new Aktion("UPDATE saldo", "UPDATE konto SET saldo = saldo WHERE ktonr = 1"),
            new Aktion("INSERT", "INSERT INTO konto (ktonr, inhaber, saldo) VALUES (99, 'Test', 0)"),
            new Aktion("DELETE", "DELETE FROM konto WHERE ktonr = 99"),
            new Aktion("CALL ueberweisen", "CALL ueberweisen(1, 1, 10)"),
            new Aktion("CREATE TABLE", "CREATE TABLE tmp_matrix (id INT)"));

    public static void main(String[] args) {
        aufraeumen();

        System.out.printf("%-18s", "Aktion");
        for (Login l : LOGINS) {
            System.out.printf("%-22s", l.user());
        }
        System.out.println();
        System.out.println("-".repeat(18 + 22 * LOGINS.size()));

        for (Aktion a : AKTIONEN) {
            System.out.printf("%-18s", a.name());
            for (Login l : LOGINS) {
                System.out.printf("%-22s", teste(l, a));
            }
            System.out.println();
        }

        aufraeumen();
    }

    static String teste(Login login, Aktion aktion) {
        try (Connection con = Db.connect(login.user(), login.password());
             Statement st = con.createStatement()) {
            con.setAutoCommit(false);
            try {
                st.execute(aktion.sql());
                return "erlaubt";
            } finally {
                con.rollback();
            }
        } catch (SQLException e) {
            int code = e.getErrorCode();
            if (code == 1142 || code == 1143 || code == 1370 || code == 1044) {
                return "verweigert (" + code + ")";
            }
            return "Fehler (" + code + ")";
        }
    }

    static void aufraeumen() {
        try (Connection con = Db.connect("tom_admin", "admin123");
             Statement st = con.createStatement()) {
            st.executeUpdate("DROP TABLE IF EXISTS tmp_matrix");
        } catch (SQLException e) {
            System.out.println("Aufräumen fehlgeschlagen: " + e.getMessage());
        }
    }
}