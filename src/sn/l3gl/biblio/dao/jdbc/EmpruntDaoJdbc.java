package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.dao.EmpruntDao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.modele.Emprunt;

public class EmpruntDaoJdbc implements EmpruntDao {

    /** Une seule requête, deux jointures ; alias a_ et d_ pour éviter les collisions de colonnes. */
    private static final String SELECT =
            "SELECT e.id, e.date_emprunt, e.date_retour_prevue, e.date_retour_effective, "
                    + "a.matricule AS a_matricule, a.type AS a_type, a.nom AS a_nom, "
                    + "a.prenom AS a_prenom, a.email AS a_email, a.niveau AS a_niveau, "
                    + "a.departement AS a_departement, "
                    + "d.code AS d_code, d.type AS d_type, d.titre AS d_titre, d.annee AS d_annee, "
                    + "d.auteur AS d_auteur, d.isbn AS d_isbn, d.filiere AS d_filiere, "
                    + "d.numero AS d_numero, d.nb_exemplaires AS d_nb_exemplaires, "
                    + "d.exemplaires_disponibles AS d_exemplaires_disponibles "
                    + "FROM emprunt e "
                    + "JOIN adherent a ON a.matricule = e.matricule "
                    + "JOIN document d ON d.code = e.code_document ";

    private static final String SQL_PAR_ID = SELECT + "WHERE e.id = ?";
    private static final String SQL_EN_COURS_ADHERENT = SELECT
            + "WHERE e.matricule = ? AND e.date_retour_effective IS NULL "
            + "ORDER BY e.date_emprunt, e.id";
    private static final String SQL_EN_COURS = SELECT
            + "WHERE e.date_retour_effective IS NULL ORDER BY e.id";
    private static final String SQL_TOUS = SELECT + "ORDER BY e.id";

    private static final String SQL_INSERT =
            "INSERT INTO emprunt (matricule, code_document, date_emprunt, date_retour_prevue) "
                    + "VALUES (?, ?, ?, ?)";
    /** La condition "> 0" protège le stock même si un autre client a emprunté entre-temps. */
    private static final String SQL_STOCK_MOINS =
            "UPDATE document SET exemplaires_disponibles = exemplaires_disponibles - 1 "
                    + "WHERE code = ? AND exemplaires_disponibles > 0";
    private static final String SQL_RETOUR =
            "UPDATE emprunt SET date_retour_effective = ? "
                    + "WHERE id = ? AND date_retour_effective IS NULL";
    private static final String SQL_STOCK_PLUS =
            "UPDATE document SET exemplaires_disponibles = exemplaires_disponibles + 1 "
                    + "WHERE code = ? AND exemplaires_disponibles < nb_exemplaires";

    /** Renseigne les paramètres ? d'une requête. */
    @FunctionalInterface
    private interface Parametres {
        void appliquer(PreparedStatement ps) throws SQLException;
    }

    private final FournisseurConnexion fournisseur;

    public EmpruntDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    // ------------------------------------------------------------------ écriture

    @Override
    public void enregistrerEmprunt(Emprunt e) {
        try (Connection cx = fournisseur.getConnexion()) {
            boolean ancienAutoCommit = cx.getAutoCommit();
            cx.setAutoCommit(false);
            try (PreparedStatement ins = cx.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stock = cx.prepareStatement(SQL_STOCK_MOINS)) {

                ins.setString(1, e.getAdherent().getMatricule());
                ins.setString(2, e.getDocument().getCode());
                ins.setDate(3, Date.valueOf(e.getDateEmprunt()));
                ins.setDate(4, Date.valueOf(e.getDateRetourPrevue()));
                ins.executeUpdate();

                stock.setString(1, e.getDocument().getCode());
                int majStock = stock.executeUpdate();
                if (majStock == 0) {
                    throw new DaoException("Stock insuffisant pour le document " + e.getDocument().getCode());
                }

                try (ResultSet cles = ins.getGeneratedKeys()) {
                    if (cles.next()) {
                        e.setId(cles.getInt(1));
                    } else {
                        throw new DaoException("Aucun identifiant généré pour l'emprunt");
                    }
                }

                cx.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    cx.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                if (ex instanceof DaoException daoEx) {
                    throw daoEx;
                }
                throw new DaoException("Échec de l'enregistrement de l'emprunt", ex);
            } finally {
                try {
                    cx.setAutoCommit(ancienAutoCommit);
                } catch (SQLException ignored) {
                    // Connexion en cours de fermeture
                }
            }
        } catch (SQLException ex) {
            throw new DaoException("Échec de l'enregistrement de l'emprunt", ex);
        }
    }

    @Override
    public void enregistrerRetour(Emprunt e) {
        if (e.getId() == null || e.getDateRetourEffective() == null) {
            throw new DaoException("Impossible d'enregistrer le retour : identifiant ou date manquante");
        }
        try (Connection cx = fournisseur.getConnexion()) {
            boolean ancienAutoCommit = cx.getAutoCommit();
            cx.setAutoCommit(false);
            try (PreparedStatement majRetour = cx.prepareStatement(SQL_RETOUR);
                 PreparedStatement majStock = cx.prepareStatement(SQL_STOCK_PLUS)) {

                majRetour.setDate(1, Date.valueOf(e.getDateRetourEffective()));
                majRetour.setInt(2, e.getId());
                int lignesModifiees = majRetour.executeUpdate();
                if (lignesModifiees == 0) {
                    throw new DaoException("Emprunt introuvable ou déjà clôturé : #" + e.getId());
                }

                majStock.setString(1, e.getDocument().getCode());
                majStock.executeUpdate();

                cx.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    cx.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                if (ex instanceof DaoException daoEx) {
                    throw daoEx;
                }
                throw new DaoException("Échec de l'enregistrement du retour pour l'emprunt #" + e.getId(), ex);
            } finally {
                try {
                    cx.setAutoCommit(ancienAutoCommit);
                } catch (SQLException ignored) {
                    // Connexion en cours de fermeture
                }
            }
        } catch (SQLException ex) {
            throw new DaoException("Échec de l'enregistrement du retour pour l'emprunt #" + e.getId(), ex);
        }
    }

    // ------------------------------------------------------------------ lecture

    @Override
    public Optional<Emprunt> trouverParId(int id) {
        List<Emprunt> resultats = executerRequete(SQL_PAR_ID, ps -> ps.setInt(1, id));
        return resultats.stream().findFirst();
    }

    @Override
    public List<Emprunt> trouverEnCoursParAdherent(String matricule) {
        return executerRequete(SQL_EN_COURS_ADHERENT, ps -> ps.setString(1, matricule));
    }

    @Override
    public List<Emprunt> trouverEnCours() {
        return executerRequete(SQL_EN_COURS, ps -> {});
    }

    @Override
    public List<Emprunt> trouverTous() {
        return executerRequete(SQL_TOUS, ps -> {});
    }

    private List<Emprunt> executerRequete(String sql, Parametres parametres) {
        List<Emprunt> liste = new ArrayList<>();
        try (Connection cx = fournisseur.getConnexion();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            parametres.appliquer(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(versEmprunt(rs));
                }
            }
            return liste;
        } catch (SQLException e) {
            throw new DaoException("Erreur de lecture des emprunts", e);
        }
    }

    private Emprunt versEmprunt(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        LocalDate dateEmprunt = rs.getDate("date_emprunt").toLocalDate();
        LocalDate dateRetourPrevue = rs.getDate("date_retour_prevue").toLocalDate();
        Date sqlDateRetour = rs.getDate("date_retour_effective");
        LocalDate dateRetourEffective = sqlDateRetour != null ? sqlDateRetour.toLocalDate() : null;

        Emprunt emprunt = new Emprunt(
                Mappeurs.versAdherent(rs, "a_"),
                Mappeurs.versDocument(rs, "d_"),
                dateEmprunt,
                dateRetourPrevue
        );
        emprunt.setId(id);
        if (dateRetourEffective != null) {
            emprunt.marquerRetour(dateRetourEffective);
        }
        return emprunt;
    }
}