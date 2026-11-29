package com.github.mariambarakzai;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try (Connection con = Db.connection("anna_kunde","kunde123");
             Statement st = con.createStatement()) {
            System.out.println("anna_kunde liest die View:");
            try (ResultSet rs = st.executeQuery("SELECT * FROM v_konto_kunde")) {
                while (rs.next()) {
                    System.out.println("  " + rs.getInt("ktonr") + " | "
                            + rs.getString("inhaber") + " | "
                            + rs.getBigDecimal("saldo"));
                }
            }
            System.out.println("anna_kunde liest die Tabelle konto:");
            try (ResultSet rs = st.executeQuery("SELECT * FROM konto")) {
                System.out.println("  erlaubt");
            } catch (SQLException e) {
                System.out.println("  verweigert (Fehlercode " + e.getErrorCode() + ")");
            }

        } catch (SQLException e) {
            System.out.println("Fehler: " + e.getMessage());
        }
    }
}