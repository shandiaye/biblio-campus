package sn.l3gl.biblio.dao;

import sn.l3gl.biblio.modele.Document;

import java.util.List;

public interface DocumentDao extends Dao<Document, String> {

    List<Document> rechercherParTitre(String motCle);
}
