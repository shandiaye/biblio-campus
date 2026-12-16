package sn.l3gl.biblio.catalogue;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import sn.l3gl.biblio.exception.DonneeInvalideException;
import sn.l3gl.biblio.modele.AvecAuteur;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Empruntable;

/** Catalogue en mémoire : documents indexés par leur code. La Map interne n'est jamais exposée. */
public class Catalogue {

    /** Tri par titre sans tenir compte de la casse, puis par code pour départager. */
    public static final Comparator<Document> PAR_TITRE =
            Comparator.comparing(Document::getTitre, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Document::getCode);

    /** Du plus récent au plus ancien, puis par titre. */
    public static final Comparator<Document> PAR_ANNEE_DECROISSANTE =
            Comparator.comparingInt(Document::getAnnee).reversed()
                    .thenComparing(Document::getTitre);

    private final Map<String, Document> documents = new LinkedHashMap<>();

    public Catalogue() { }

    public Catalogue(Collection<? extends Document> initiaux) {
        initiaux.forEach(this::ajouter);
    }

    public void ajouter(Document d) {
        Objects.requireNonNull(d, "document obligatoire");
        if (documents.putIfAbsent(d.getCode(), d) != null) {
            throw new DonneeInvalideException("Code déjà présent dans le catalogue : " + d.getCode());
        }
    }

    public boolean retirer(String code) {
        return documents.remove(cle(code)) != null;
    }

    public Optional<Document> trouver(String code) {
        return Optional.ofNullable(documents.get(cle(code)));
    }

    public int taille() {
        return documents.size();
    }

    /** Copie non modifiable : la Map interne n'est jamais exposée. */
    public List<Document> tous() {
        return List.copyOf(documents.values());
    }

    public List<Document> trier(Comparator<? super Document> ordre) {
        return documents.values().stream().sorted(ordre).toList();
    }

    public List<Document> rechercher(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return List.of();
        }
        String m = motCle.toLowerCase();
        return documents.values().stream()
                .filter(d -> d.getTitre().toLowerCase().contains(m))
                .toList();
    }

    public List<Document> empruntablesDisponibles() {
        return documents.values().stream()
                .filter(d -> d instanceof Empruntable && d.estDisponible())
                .toList();
    }

    /** Documents regroupés par type (LIVRE, MEMOIRE, REVUE), clés triées. */
    public Map<String, List<Document>> parType() {
        return documents.values().stream()
                .collect(Collectors.groupingBy(Document::getType, TreeMap::new, Collectors.toList()));
    }

    public Map<String, Long> nombreParType() {
        return documents.values().stream()
                .collect(Collectors.groupingBy(Document::getType, TreeMap::new, Collectors.counting()));
    }

    /** Auteurs sans doublon, triés (seuls les documents AvecAuteur en ont). */
    public SortedSet<String> auteurs() {
        return documents.values().stream()
                .filter(AvecAuteur.class::isInstance)
                .map(AvecAuteur.class::cast)
                .map(AvecAuteur::getAuteur)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** Fraction entre 0 et 1 : exemplaires disponibles / exemplaires au total. */
    public double tauxDisponibilite() {
        int total = documents.values().stream().mapToInt(Document::getNbExemplaires).sum();
        int dispo = documents.values().stream().mapToInt(Document::getExemplairesDisponibles).sum();
        return total == 0 ? 0 : (double) dispo / total;
    }

    /** Les codes sont stockés en majuscules : on normalise la clé de recherche. */
    private static String cle(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }

}
