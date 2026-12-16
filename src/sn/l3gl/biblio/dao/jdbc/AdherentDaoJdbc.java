package sn.l3gl.biblio.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.dao.Dao;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Enseignant;
import sn.l3gl.biblio.modele.Etudiant;

public class AdherentDaoJdbc implements AdherentDao {

    private static final String COLONNES =
            "matricule, type, nom, prenom, email, niveau, departement";
    private static final String SQL_PAR_ID =
            "SELECT " + COLONNES + " FROM adherent WHERE matricule = ?";
    private static final String SQL_TOUS =
            "SELECT " + COLONNES + " FROM adherent ORDER BY nom, prenom";
    private static final String SQL_INSERT =
            "INSERT INTO adherent (" + COLONNES + ") VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE adherent SET nom = ?, prenom = ?, email = ? WHERE matricule = ?";
    private static final String SQL_DELETE =
            "DELETE FROM adherent WHERE matricule = ?";

    private final FournisseurConnexion fournisseur;

    public AdherentDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Override
    public void ajouter(Adherent a) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_INSERT)) {
            ps.setString(1, a.getMatricule());
            ps.setString(2, a.getType());
            ps.setString(3, a.getNom());
            ps.setString(4, a.getPrenom());
            ps.setString(5, a.getEmail());

            if (a instanceof Etudiant e) {
                ps.setString(6, e.getNiveau());
                ps.setNull(7, Types.VARCHAR);
            } else if (a instanceof Enseignant e) {
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, e.getDepartement());
            } else {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur d'ajout de l'adhérent " + a.getMatricule(), e);
        }
    }

    @Override
    public Optional<Adherent> trouverParId(String matricule) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_PAR_ID)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(Mappeurs.versAdherent(rs, "")) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur de lecture de l'adhérent " + matricule, e);
        }
    }

    @Override
    public List<Adherent> trouverTous() {
        List<Adherent> resultat = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_TOUS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(Mappeurs.versAdherent(rs, ""));
            }
            return resultat;
        } catch (SQLException e) {
            throw new DaoException("Erreur de lecture de la liste des adhérents", e);
        }
    }

    @Override
    public boolean modifier(Adherent a) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, a.getNom());
            ps.setString(2, a.getPrenom());
            ps.setString(3, a.getEmail());
            ps.setString(4, a.getMatricule());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur de modification de l'adhérent " + a.getMatricule(), e);
        }
    }

    @Override
    public boolean supprimer(String matricule) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_DELETE)) {
            ps.setString(1, matricule);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur de suppression de l'adhérent " + matricule, e);
        }
    }
}
