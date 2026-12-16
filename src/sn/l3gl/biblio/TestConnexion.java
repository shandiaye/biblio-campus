package sn.l3gl.biblio;

import java.sql.*;

public class TestConnexion {
    private static final String URL =
            "jdbc:mysql://localhost:3306/biblio_campus?serverTimezone=Africa/Dakar";
    private static final String UTILISATEUR = "biblio";
    private static final String MOT_DE_PASSE = "biblio2026";

    public static void main(String[] args) {
        try (Connection cx = DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
             Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM document")) {
            rs.next();
            System.out.println("Connexion réussie : " + rs.getInt(1) + " documents en base.");
        } catch (SQLException e) {
            System.err.println("Échec de connexion : " + e.getMessage());
        }
    }
}
