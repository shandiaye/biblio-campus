package sn.l3gl.biblio.dao.memoire;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.modele.Document;

public class DocumentDaoMemoire implements DocumentDao {

    private final TreeMap<String, Document> documents = new TreeMap<>();

    private static String normaliserCode(String code) {
        return Objects.requireNonNull(code, "Le code ne peut pas être null")
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    @Override
    public void ajouter(Document document) {
        Objects.requireNonNull(document, "Le document ne peut pas être null");
        documents.put(normaliserCode(document.getCode()), document);
    }

    @Override
    public Optional<Document> trouverParId(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(documents.get(normaliserCode(code)));
    }

    @Override
    public List<Document> trouverTous() {
        return List.copyOf(documents.values());
    }

    @Override
    public boolean modifier(Document document) {
        Objects.requireNonNull(document, "Le document ne peut pas être null");
        String cle = normaliserCode(document.getCode());
        if (!documents.containsKey(cle)) {
            return false;
        }
        documents.put(cle, document);
        return true;
    }

    @Override
    public boolean supprimer(String code) {
        if (code == null) {
            return false;
        }
        return documents.remove(normaliserCode(code)) != null;
    }

    @Override
    public List<Document> rechercherParTitre(String motCle) {
        String recherche = (motCle == null ? "" : motCle.toLowerCase(Locale.ROOT));
        return documents.values().stream()
                .filter(d -> d.getTitre().toLowerCase(Locale.ROOT).contains(recherche))
                .toList();
    }
}
