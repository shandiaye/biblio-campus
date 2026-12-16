package sn.l3gl.biblio.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.modele.AvecAuteur;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;

/** Table unique "document" : la colonne type indique la sous-classe à instancier. */
public class DocumentDaoJdbc implements DocumentDao {

    private static final String COLONNES =
            "code, type, titre, annee, auteur, isbn, filiere, numero, "
                    + "nb_exemplaires, exemplaires_disponibles";
    private static final String SQL_PAR_ID =
            "SELECT " + COLONNES + " FROM document WHERE code = ?";
    private static final String SQL_TOUS =
            "SELECT " + COLONNES + " FROM document ORDER BY code";
    private static final String SQL_INSERT =
            "INSERT INTO document (" + COLONNES + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE document SET titre = ?, annee = ?, exemplaires_disponibles = ? WHERE code = ?";
    private static final String SQL_DELETE =
            "DELETE FROM document WHERE code = ?";
    private static final String SQL_RECHERCHE =
            "SELECT " + COLONNES + " FROM document WHERE titre LIKE ? ORDER BY code";

    private final FournisseurConnexion fournisseur;

    public DocumentDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Override
    public void ajouter(Document d) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_INSERT)) {
            ps.setString(1, d.getCode());
            ps.setString(2, d.getType());
            ps.setString(3, d.getTitre());
            ps.setInt(4, d.getAnnee());
            // colonnes propres aux sous-classes : NULL si non concernées
            if (d instanceof AvecAuteur a) {
                ps.setString(5, a.getAuteur());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            if (d instanceof Livre l) {
                ps.setString(6, l.getIsbn());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            if (d instanceof Memoire m) {
                ps.setString(7, m.getFiliere());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            if (d instanceof Revue r) {
                ps.setInt(8, r.getNumero());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            ps.setInt(9, d.getNbExemplaires());
            ps.setInt(10, d.getExemplairesDisponibles());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur d'ajout du document " + d.getCode(), e);
        }
    }

    @Override
    public Optional<Document> trouverParId(String code) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_PAR_ID)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(Mappeurs.versDocument(rs, "")) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur de lecture du document " + code, e);
        }
    }

    @Override
    public List<Document> trouverTous() {
        List<Document> resultat = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_TOUS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(Mappeurs.versDocument(rs, ""));
            }
            return resultat;
        } catch (SQLException e) {
            throw new DaoException("Erreur de lecture de la liste des documents", e);
        }
    }

    @Override
    public boolean modifier(Document d) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, d.getTitre());
            ps.setInt(2, d.getAnnee());
            ps.setInt(3, d.getExemplairesDisponibles());
            ps.setString(4, d.getCode());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur de modification du document " + d.getCode(), e);
        }
    }

    @Override
    public boolean supprimer(String code) {
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_DELETE)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur de suppression du document " + code, e);
        }
    }

    @Override
    public List<Document> rechercherParTitre(String motCle) {
        List<Document> resultat = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(SQL_RECHERCHE)) {
            ps.setString(1, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(Mappeurs.versDocument(rs, ""));
                }
            }
            return resultat;
        } catch (SQLException e) {
            throw new DaoException("Erreur de recherche de documents avec le mot-clé '" + motCle + "'", e);
        }
    }
}