package sn.l3gl.biblio;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.dao.jdbc.AdherentDaoJdbc;
import sn.l3gl.biblio.dao.jdbc.ConnexionMySql;
import sn.l3gl.biblio.dao.jdbc.DocumentDaoJdbc;
import sn.l3gl.biblio.dao.jdbc.EmpruntDaoJdbc;
import sn.l3gl.biblio.dao.jdbc.FournisseurConnexion;
import sn.l3gl.biblio.dao.memoire.AdherentDaoMemoire;
import sn.l3gl.biblio.dao.memoire.DocumentDaoMemoire;
import sn.l3gl.biblio.dao.memoire.EmpruntDaoMemoire;
import sn.l3gl.biblio.dao.memoire.JeuDeDonnees;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.presentation.AffichageConsole;
import sn.l3gl.biblio.presentation.Scenario;
import sn.l3gl.biblio.service.EmpruntService;
import sn.l3gl.biblio.service.StatistiquesService;
import sn.l3gl.biblio.service.penalite.PenaliteJournaliere;
import sn.l3gl.biblio.service.penalite.PenalitePlafonnee;
import sn.l3gl.biblio.service.penalite.PolitiquePenalite;
import sn.l3gl.biblio.service.regle.Regles;

public class Main {

    private static final ZoneId FUSEAU_DAKAR = ZoneId.of("Africa/Dakar");
    private static final long TARIF_JOURNALIER_FCFA = 100L;
    private static final long PLAFOND_PENALITE_FCFA = 5_000L;

    public static void main(String[] args) {
        boolean modeMemoire = false;
        LocalDate dateReference = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("--memoire".equals(arg)) {
                modeMemoire = true;
            } else if ("--date".equals(arg) && i + 1 < args.length) {
                dateReference = LocalDate.parse(args[++i]);
            } else if (arg.startsWith("--date=")) {
                dateReference = LocalDate.parse(arg.substring("--date=".length()));
            }
        }

        Clock horloge = construireHorloge(dateReference);
        AffichageConsole affichage = new AffichageConsole(System.out);

        try {
            AdherentDao adherents;
            DocumentDao documents;
            EmpruntDao emprunts;

            if (modeMemoire) {
                DocumentDaoMemoire docMemoire = new DocumentDaoMemoire();
                AdherentDaoMemoire adhMemoire = new AdherentDaoMemoire();
                EmpruntDaoMemoire empMemoire = new EmpruntDaoMemoire(docMemoire);
                JeuDeDonnees.remplir(docMemoire, adhMemoire, empMemoire);
                documents = docMemoire;
                adherents = adhMemoire;
                emprunts = empMemoire;
            } else {
                FournisseurConnexion fournisseur = ConnexionMySql.depuisFichier("db.properties");
                adherents = new AdherentDaoJdbc(fournisseur);
                documents = new DocumentDaoJdbc(fournisseur);
                emprunts = new EmpruntDaoJdbc(fournisseur);
            }

            PolitiquePenalite penalite = new PenalitePlafonnee(
                    new PenaliteJournaliere(TARIF_JOURNALIER_FCFA),
                    PLAFOND_PENALITE_FCFA
            );

            EmpruntService service = new EmpruntService(
                    adherents,
                    documents,
                    emprunts,
                    Regles.standard(),
                    penalite,
                    horloge
            );
            StatistiquesService stats = new StatistiquesService(emprunts);

            new Scenario(service, stats, documents, affichage).executer();
        } catch (DaoException e) {
            affichage.afficherErreurDao(e);
        }
    }

    private static Clock construireHorloge(LocalDate dateReference) {
        if (dateReference == null) {
            return Clock.system(FUSEAU_DAKAR);
        }
        Instant instant = dateReference.atStartOfDay(FUSEAU_DAKAR).toInstant();
        return Clock.fixed(instant, FUSEAU_DAKAR);
    }
}