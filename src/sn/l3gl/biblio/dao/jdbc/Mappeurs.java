package sn.l3gl.biblio.dao.jdbc;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.modele.Enseignant;
import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;


final class Mappeurs {

    private Mappeurs() { }

    static Adherent versAdherent(ResultSet rs, String p) throws SQLException {
        String type = rs.getString(p + "type");
        String matricule = rs.getString(p + "matricule");
        String nom = rs.getString(p + "nom");
        String prenom = rs.getString(p + "prenom");
        String email = rs.getString(p + "email");
        return switch (type) {
            case "ETUDIANT" -> new Etudiant(matricule, nom, prenom, email, rs.getString(p + "niveau"));
            case "ENSEIGNANT" -> new Enseignant(matricule, nom, prenom, email, rs.getString(p + "departement"));
            default -> throw new DaoException("Type d'adhérent inconnu en base : " + type);
        };
    }

    static Document versDocument(ResultSet rs, String p) throws SQLException {
        String type = rs.getString(p + "type");
        String code = rs.getString(p + "code");
        String titre = rs.getString(p + "titre");
        int annee = rs.getInt(p + "annee");
        int nb = rs.getInt(p + "nb_exemplaires");
        Document d = switch (type) {
            case "LIVRE" -> new Livre(code, titre, annee,
                    rs.getString(p + "auteur"), rs.getString(p + "isbn"), nb);
            case "MEMOIRE" -> new Memoire(code, titre, annee,
                    rs.getString(p + "auteur"), rs.getString(p + "filiere"));
            case "REVUE" -> new Revue(code, titre, annee, rs.getInt(p + "numero"), nb);
            default -> throw new DaoException("Type de document inconnu en base : " + type);
        };
        d.setExemplairesDisponibles(rs.getInt(p + "exemplaires_disponibles"));
        return d;
    }

    static Emprunt versEmprunt(ResultSet rs) throws SQLException {
        Adherent a = versAdherent(rs, "a_");
        Document d = versDocument(rs, "d_");
        Emprunt e = new Emprunt(a, d,
                rs.getDate("date_emprunt").toLocalDate(),
                rs.getDate("date_retour_prevue").toLocalDate());
        e.setId(rs.getInt("id"));
        Date retour = rs.getDate("date_retour_effective"); // peut être NULL
        if (retour != null) {
            e.marquerRetour(retour.toLocalDate());
        }
        return e;
    }
}
