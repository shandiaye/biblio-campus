package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

public class ConnexionMySql implements FournisseurConnexion{
    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    public ConnexionMySql(String url, String utilisateur, String motDePasse) {
        this.url = Objects.requireNonNull(url, "db.url manquant");
        this.utilisateur = Objects.requireNonNull(utilisateur, "db.user manquant");
        this.motDePasse = Objects.requireNonNull(motDePasse, "db.password manquant");
    }

    /** Lit db.url, db.user et db.password dans une ressource du classpath. */
    public static ConnexionMySql depuisFichier(String ressource) {
        Properties p = new Properties();
        try (InputStream in = ConnexionMySql.class.getClassLoader().getResourceAsStream(ressource)) {
            if (in == null) {
                throw new DaoException("Fichier de configuration introuvable : " + ressource);
            }
            p.load(in);
        } catch (IOException e) {
            throw new DaoException("Lecture impossible de " + ressource, e); // cause conservée
        }
        return new ConnexionMySql(p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }

    @Override
    public Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

}
