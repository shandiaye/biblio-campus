package sn.l3gl.biblio.dao;

import java.util.List;
import java.util.Optional;
import sn.l3gl.biblio.modele.Emprunt;

// Pas de CRUD libre : un emprunt s'enregistre puis se clôt par un retour.
public interface EmpruntDao {
    /** INSERT de l'emprunt + décrément du stock, dans UNE transaction. Affecte l'id généré. */
    void enregistrerEmprunt(Emprunt emprunt);

    /** UPDATE de la date de retour + incrément du stock, dans UNE transaction. */
    void enregistrerRetour(Emprunt emprunt);

    Optional<Emprunt> trouverParId(int id);

    List<Emprunt> trouverEnCoursParAdherent(String matricule);

    List<Emprunt> trouverEnCours();

    List<Emprunt> trouverTous();
}
