package sn.l3gl.biblio;
import java.util.List;
import sn.l3gl.biblio.catalogue.Catalogue;
import sn.l3gl.biblio.modele.*;

public class TestCatalogue {
    private static Livre livre(String code, String titre, int annee, String auteur,
                               String isbn, int nb, int dispo) {
        Livre l = new Livre(code, titre, annee, auteur, isbn, nb);
        l.setExemplairesDisponibles(dispo);
        return l;
    }

    public static void main(String[] args) {
        Catalogue c = new Catalogue(List.of(
                livre("L001", "Clean Code", 2008, "Robert C. Martin", "9780132350884", 3, 1),
                livre("L002", "Effective Java", 2018, "Joshua Bloch", "9780134685991", 2, 1),
                livre("L003", "Head First Design Patterns", 2020, "Eric Freeman", "9781492078005", 2, 2),
                livre("L004", "Design Patterns", 1994, "Erich Gamma", "9780201633610", 1, 0),
                livre("L005", "Refactoring", 2018, "Martin Fowler", "9780134757599", 1, 0),
                livre("L006", "Introduction to Algorithms", 2022, "Thomas H. Cormen", "9780262046305", 2, 2),
                new Memoire("M001", "Application de gestion des inscriptions en ligne", 2025,
                        "Moustapha Gueye", "Génie Logiciel"),
                new Memoire("M002", "Supervision d'un réseau de campus avec SNMP", 2024,
                        "Khady Mbaye", "Réseaux et Télécoms"),
                new Revue("R001", "Communications of the ACM", 2025, 11, 1),
                new Revue("R002", "IEEE Software", 2025, 6, 2)
        ));

        System.out.println("=== Par titre ===");
        c.trier(Catalogue.PAR_TITRE).forEach(System.out::println);
        System.out.println("=== Par année décroissante ===");
        c.trier(Catalogue.PAR_ANNEE_DECROISSANTE).forEach(System.out::println);
        System.out.println("=== Nombre par type === " + c.nombreParType());
        System.out.println("=== Auteurs (" + c.auteurs().size() + ") === " + c.auteurs());
        System.out.printf("Taux de disponibilité : %.0f %%%n", c.tauxDisponibilite() * 100);
        System.out.println("rechercher(\"design\") : " + c.rechercher("design").size() + " résultat(s)");
    }
}
