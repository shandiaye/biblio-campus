package sn.l3gl.biblio.presentation;

import java.io.PrintStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.SortedSet;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.service.StatistiquesService;

public class AffichageConsole {

    private static final String LIGNE_LARGE = "============================================================";
    private static final String LIGNE_SECTION = "------------------------------------------------------------";

    private final PrintStream out;
    private final NumberFormat formatEspace;

    public AffichageConsole(PrintStream out) {
        this.out = Objects.requireNonNull(out, "Le flux de sortie ne peut pas être null");
        this.formatEspace = NumberFormat.getIntegerInstance(Locale.FRANCE);
        this.formatEspace.setGroupingUsed(true);
    }

    private void afficherTitreSection(String titre) {
        out.println();
        out.println(LIGNE_SECTION);
        out.println("  " + titre.toUpperCase(Locale.ROOT));
        out.println(LIGNE_SECTION);
    }

    public void afficherEnTete(LocalDate dateDuJour) {
        out.println(LIGNE_LARGE);
        out.println("          BIBLIOCAMPUS — DATE DU JOUR : " + dateDuJour);
        out.println(LIGNE_LARGE);
    }

    public void afficherCatalogueTrie(List<Document> documents) {
        afficherTitreSection("Catalogue trié par titre");
        for (Document d : documents) {
            out.println("  • " + d);
        }
    }

    public void afficherDocumentsParType(Map<String, List<Document>> parType) {
        afficherTitreSection("Documents par type");
        for (Map.Entry<String, List<Document>> entree : parType.entrySet()) {
            String type = entree.getKey();
            List<Document> docs = entree.getValue();
            out.println("  [" + type + "] (" + docs.size() + ")");
            for (Document d : docs) {
                out.println("      - " + d.getCode() + " : " + d.getTitre());
            }
            out.println();
        }
    }

    public void afficherAuteurs(SortedSet<String> auteurs) {
        afficherTitreSection("Auteurs");
        out.println("  " + String.join(", ", auteurs));
    }

    public void afficherTauxDisponibilite(double taux) {
        long pourcent = Math.round(taux * 100.0);
        out.println();
        out.println("  Taux de disponibilité global : " + pourcent + "%");
    }

    public void afficherDebutDemandes() {
        afficherTitreSection("Demandes d'emprunt");
    }

    public void afficherEmpruntOk(Emprunt emprunt) {
        out.println("  [OK]     " + emprunt.getAdherent().getMatricule()
                + " emprunte « " + emprunt.getDocument().getTitre() + " »"
                + "  ->  Emprunt n°" + emprunt.getId()
                + ", retour prévu le " + emprunt.getDateRetourPrevue());
    }

    public void afficherRefusEmprunt(EmpruntImpossibleException ex) {
        out.println("  [REFUS]  " + ex.getMotif() + " — " + ex.getMessage());
    }

    public void afficherErreur(String message) {
        out.println("  [ERREUR] " + message);
    }

    public void afficherErreurDao(DaoException ex) {
        out.println();
        out.println(LIGNE_SECTION);
        out.println("  [ERREUR DAO] " + ex.getMessage());
        if (ex.getCause() != null) {
            out.println("  Cause        : " + ex.getCause().getMessage());
        }
        out.println(LIGNE_SECTION);
    }

    public void afficherRetardsEnCours(List<Emprunt> retards, LocalDate dateDuJour) {
        afficherTitreSection("Retards en cours");
        if (retards.isEmpty()) {
            out.println("  Aucun emprunt en retard à la date du " + dateDuJour + ".");
            return;
        }
        for (Emprunt e : retards) {
            long jours = e.joursDeRetard(dateDuJour);
            out.println("  • Emprunt #" + e.getId()
                    + " | " + e.getAdherent().getNomComplet()
                    + " | « " + e.getDocument().getTitre() + " »"
                    + " | " + jours + " j de retard");
        }
    }

    public void afficherDebutRetours() {
        afficherTitreSection("Retours");
    }

    public void afficherRetourOk(int idEmprunt, long joursRetard, long penaliteFcfa) {
        if (joursRetard > 0) {
            out.println("  [OK]     Retour de l'emprunt n°" + idEmprunt
                    + "  |  " + joursRetard + " j de retard"
                    + "  |  Pénalité : " + formaterMontant(penaliteFcfa) + " FCFA");
        } else {
            out.println("  [OK]     Retour de l'emprunt n°" + idEmprunt
                    + "  |  À l'heure"
                    + "  |  Pénalité : 0 FCFA");
        }
    }

    public void afficherStatistiques(StatistiquesService stats, LocalDate dateDuJour) {
        afficherTitreSection("Statistiques");
        out.println("  Top documents empruntés :");
        stats.topDocumentsEmpruntes(3).forEach((titre, nb) ->
                out.println("      - " + titre + " : " + nb + " emprunt(s)"));

        out.println();
        out.println("  Emprunts par type d'adhérent : " + stats.empruntsParTypeAdherent());
        out.println("  Adhérents en retard           : " + stats.nombreAdherentsEnRetard(dateDuJour));
        long tauxRetourHeure = Math.round(stats.tauxRetourALHeure() * 100.0);
        out.println("  Retours à l'heure             : " + tauxRetourHeure + "%");
        out.println(LIGNE_LARGE);
    }

    private String formaterMontant(long montant) {
        return formatEspace.format(montant).replace('\u00A0', ' ');
    }
}
