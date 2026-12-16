package sn.l3gl.biblio.dao.memoire;

import java.time.LocalDate;
import java.util.Objects;
import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.modele.Enseignant;
import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;

public final class JeuDeDonnees {

    private JeuDeDonnees() {
    }

    public static void remplir(DocumentDaoMemoire documents,
                               AdherentDaoMemoire adherents,
                               EmpruntDaoMemoire emprunts) {
        Objects.requireNonNull(documents);
        Objects.requireNonNull(adherents);
        Objects.requireNonNull(emprunts);

        // Adhérents
        Etudiant e001 = new Etudiant("E001", "Diop", "Awa", "awa.diop@etu.campus.sn", "L3");
        Etudiant e002 = new Etudiant("E002", "Ndiaye", "Moussa", "moussa.ndiaye@etu.campus.sn", "L3");
        Etudiant e003 = new Etudiant("E003", "Fall", "Fatou", "fatou.fall@etu.campus.sn", "M1");
        Etudiant e004 = new Etudiant("E004", "Sow", "Ibrahima", "ibrahima.sow@etu.campus.sn", "L2");
        Enseignant p001 = new Enseignant("P001", "Sarr", "Mamadou", "mamadou.sarr@campus.sn", "Génie Logiciel");
        Enseignant p002 = new Enseignant("P002", "Ba", "Aïssatou", "aissatou.ba@campus.sn", "Réseaux et Télécoms");

        adherents.ajouter(e001);
        adherents.ajouter(e002);
        adherents.ajouter(e003);
        adherents.ajouter(e004);
        adherents.ajouter(p001);
        adherents.ajouter(p002);

        // Documents (stock total initial, puis ajusté selon le jeu d'emprunts)
        Livre l001 = new Livre("L001", "Clean Code", 2008, "Robert C. Martin", "9780132350884", 3);
        Livre l002 = new Livre("L002", "Effective Java", 2018, "Joshua Bloch", "9780134685991", 2);
        Livre l003 = new Livre("L003", "Head First Design Patterns", 2020, "Eric Freeman", "9781492078005", 2);
        Livre l004 = new Livre("L004", "Design Patterns", 1994, "Erich Gamma", "9780201633610", 1);
        Livre l005 = new Livre("L005", "Refactoring", 2018, "Martin Fowler", "9780134757599", 1);
        Livre l006 = new Livre("L006", "Introduction to Algorithms", 2022, "Thomas H. Cormen", "9780262046305", 2);

        Memoire m001 = new Memoire("M001", "Application de gestion des inscriptions en ligne", 2025,
                "Moustapha Gueye", "Génie Logiciel");
        Memoire m002 = new Memoire("M002", "Supervision d'un réseau de campus avec SNMP", 2024,
                "Khady Mbaye", "Réseaux et Télécoms");

        Revue r001 = new Revue("R001", "Communications of the ACM", 2025, 1, 11);
        Revue r002 = new Revue("R002", "IEEE Software", 2025, 2, 6);

        documents.ajouter(l001);
        documents.ajouter(l002);
        documents.ajouter(l003);
        documents.ajouter(l004);
        documents.ajouter(l005);
        documents.ajouter(l006);
        documents.ajouter(m001);
        documents.ajouter(m002);
        documents.ajouter(r001);
        documents.ajouter(r002);

        // Emprunts 1 à 8 (identiques au script SQL)
        ajouterEmpruntInitial(emprunts, documents, 1, e001, l001,
                LocalDate.of(2026, 11, 10), LocalDate.of(2026, 12, 1), null);
        ajouterEmpruntInitial(emprunts, documents, 2, e001, l002,
                LocalDate.of(2026, 11, 15), LocalDate.of(2026, 12, 6), null);
        ajouterEmpruntInitial(emprunts, documents, 3, e002, l005,
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 22), null);
        ajouterEmpruntInitial(emprunts, documents, 4, p001, l004,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 22), null);
        ajouterEmpruntInitial(emprunts, documents, 5, e003, m001,
                LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 11));
        ajouterEmpruntInitial(emprunts, documents, 6, e004, l001,
                LocalDate.of(2026, 9, 15), LocalDate.of(2026, 10, 6), LocalDate.of(2026, 10, 10));
        ajouterEmpruntInitial(emprunts, documents, 7, e002, l003,
                LocalDate.of(2026, 9, 20), LocalDate.of(2026, 10, 11), LocalDate.of(2026, 10, 5));
        ajouterEmpruntInitial(emprunts, documents, 8, e003, l001,
                LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 11), null);

        // Ajustement du stock disponible pour refléter les emprunts encore en cours (1, 2, 3, 4, 8)
        l001.setExemplairesDisponibles(1); // 3 total - 2 en cours (emprunts 1 et 8)
        l002.setExemplairesDisponibles(1); // 2 total - 1 en cours (emprunt 2)
        l003.setExemplairesDisponibles(2); // emprunt 7 déjà rendu
        l004.setExemplairesDisponibles(0); // 1 total - 1 en cours (emprunt 4)
        l005.setExemplairesDisponibles(0); // 1 total - 1 en cours (emprunt 3)
        l006.setExemplairesDisponibles(2);
        m001.setExemplairesDisponibles(1); // emprunt 5 déjà rendu
        m002.setExemplairesDisponibles(1);
        r001.setExemplairesDisponibles(1);
        r002.setExemplairesDisponibles(2);
    }

    private static void ajouterEmpruntInitial(EmpruntDaoMemoire emprunts,
                                              DocumentDaoMemoire documents,
                                              int id,
                                              Adherent adherent,
                                              Document document,
                                              LocalDate dateEmprunt,
                                              LocalDate dateRetourPrevue,
                                              LocalDate dateRetourEffective) {
        Emprunt emprunt = new Emprunt(adherent, document, dateEmprunt, dateRetourPrevue);
        emprunt.setId(id);
        if (dateRetourEffective != null) {
            emprunt.marquerRetour(dateRetourEffective);
        }
        // Ajout direct via l'historique interne pour ne pas altérer le stock deux fois
        emprunts.ajouterDirectement(emprunt);
        documents.modifier(document);
    }

    // Méthode package-private ou publique utile si besoin
}
