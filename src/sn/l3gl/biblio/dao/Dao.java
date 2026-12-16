package sn.l3gl.biblio.dao;

import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Document;

import java.util.List;
import java.util.Optional;

public interface Dao <T, ID> {
    void ajouter(T entite);
    Optional<T> trouverParId(ID id);
    List<T> trouverTous();
    boolean modifier(T entite);   // vrai si une ligne a été modifiée
    boolean supprimer(ID id);     // vrai si une ligne a été supprimée

    public interface DocumentDao extends Dao<Document, String> {
        List<Document> rechercherParTitre(String motCle);
    }

    public interface AdherentDao extends Dao<Adherent, String> { }
}


