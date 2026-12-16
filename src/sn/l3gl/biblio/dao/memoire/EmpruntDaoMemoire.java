package sn.l3gl.biblio.dao.memoire;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;

public class EmpruntDaoMemoire implements EmpruntDao {

    private final DocumentDao documentDao;
    private final List<Emprunt> emprunts = new ArrayList<>();
    private int prochainId = 1;

    public EmpruntDaoMemoire(DocumentDao documentDao) {
        this.documentDao = Objects.requireNonNull(documentDao, "Le DocumentDao ne peut pas être null");
    }

    @Override
    public void enregistrerEmprunt(Emprunt emprunt) {
        Objects.requireNonNull(emprunt, "L'emprunt ne peut pas être null");

        Document doc = documentDao.trouverParId(emprunt.getDocument().getCode())
                .orElseThrow(() -> new DaoException("Document introuvable : " + emprunt.getDocument().getCode()));

        if (!doc.estDisponible()) {
            throw new DaoException("Stock insuffisant pour le document " + doc.getCode());
        }

        doc.sortirExemplaire();
        documentDao.modifier(doc);

        if (emprunt.getId() == null) {
            emprunt.setId(prochainId++);
        } else if (emprunt.getId() >= prochainId) {
            prochainId = emprunt.getId() + 1;
        }

        emprunts.add(emprunt);
    }

    @Override
    public void enregistrerRetour(Emprunt emprunt) {
        Objects.requireNonNull(emprunt, "L'emprunt ne peut pas être null");
        if (emprunt.getId() == null || emprunt.getDateRetourEffective() == null) {
            throw new DaoException("Retour invalide : identifiant ou date de retour manquante");
        }

        Emprunt existant = trouverParId(emprunt.getId())
                .orElseThrow(() -> new DaoException("Emprunt introuvable : #" + emprunt.getId()));

        if (existant.getDateRetourEffective() == null) {
            existant.marquerRetour(emprunt.getDateRetourEffective());
        }

        Document doc = documentDao.trouverParId(existant.getDocument().getCode())
                .orElseThrow(() -> new DaoException("Document introuvable : " + existant.getDocument().getCode()));

        doc.rentrerExemplaire();
        documentDao.modifier(doc);
    }

    void ajouterDirectement(Emprunt emprunt) {
        if (emprunt.getId() != null && emprunt.getId() >= prochainId) {
            prochainId = emprunt.getId() + 1;
        }
        emprunts.add(emprunt);
    }

    @Override
    public Optional<Emprunt> trouverParId(int id) {
        return emprunts.stream()
                .filter(e -> e.getId() != null && e.getId() == id)
                .findFirst();
    }

    @Override
    public List<Emprunt> trouverEnCoursParAdherent(String matricule) {
        String cible = matricule == null ? "" : matricule.trim().toUpperCase(Locale.ROOT);
        return emprunts.stream()
                .filter(Emprunt::estEnCours)
                .filter(e -> e.getAdherent().getMatricule().equalsIgnoreCase(cible))
                .sorted(Comparator.comparing(Emprunt::getDateEmprunt)
                        .thenComparingInt(e -> e.getId() == null ? Integer.MAX_VALUE : e.getId()))
                .toList();
    }

    @Override
    public List<Emprunt> trouverEnCours() {
        return emprunts.stream()
                .filter(Emprunt::estEnCours)
                .sorted(Comparator.comparingInt(e -> e.getId() == null ? Integer.MAX_VALUE : e.getId()))
                .toList();
    }

    @Override
    public List<Emprunt> trouverTous() {
        return emprunts.stream()
                .sorted(Comparator.comparingInt(e -> e.getId() == null ? Integer.MAX_VALUE : e.getId()))
                .toList();
    }
}