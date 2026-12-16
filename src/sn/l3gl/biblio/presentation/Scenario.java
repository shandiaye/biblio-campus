package sn.l3gl.biblio.presentation;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import sn.l3gl.biblio.catalogue.Catalogue;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.exception.BiblioException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.service.EmpruntService;
import sn.l3gl.biblio.service.StatistiquesService;

public class Scenario {

    private final EmpruntService empruntService;
    private final StatistiquesService statistiquesService;
    private final DocumentDao documentDao;
    private final AffichageConsole affichage;

    public Scenario(EmpruntService empruntService,
                    StatistiquesService statistiquesService,
                    DocumentDao documentDao,
                    AffichageConsole affichage) {
        this.empruntService = Objects.requireNonNull(empruntService);
        this.statistiquesService = Objects.requireNonNull(statistiquesService);
        this.documentDao = Objects.requireNonNull(documentDao);
        this.affichage = Objects.requireNonNull(affichage);
    }

    public void executer() {
        LocalDate dateDuJour = empruntService.aujourdHui();
        Catalogue catalogue = new Catalogue(documentDao.trouverTous());

        affichage.afficherEnTete(dateDuJour);
        affichage.afficherCatalogueTrie(catalogue.trier(Catalogue.PAR_TITRE));
        affichage.afficherDocumentsParType(catalogue.parType());
        affichage.afficherAuteurs(catalogue.auteurs());
        affichage.afficherTauxDisponibilite(catalogue.tauxDisponibilite());

        affichage.afficherDebutDemandes();
        tenterEmprunt("E004", "L003");
        tenterEmprunt("E002", "L006");
        tenterEmprunt("E001", "L003");
        tenterEmprunt("E001", "L006");
        tenterEmprunt("E003", "L001");
        tenterEmprunt("E004", "R001");
        tenterEmprunt("P002", "L005");
        tenterEmprunt("X999", "L001");

        List<Emprunt> retards = empruntService.empruntsEnRetard();
        affichage.afficherRetardsEnCours(retards, dateDuJour);

        affichage.afficherDebutRetours();
        tenterRetour(3);
        tenterRetour(5);

        tenterEmprunt("P002", "L005");

        affichage.afficherStatistiques(statistiquesService, dateDuJour);
    }

    private void tenterEmprunt(String matricule, String codeDocument) {
        try {
            Emprunt emprunt = empruntService.emprunter(matricule, codeDocument);
            affichage.afficherEmpruntOk(emprunt);
        } catch (EmpruntImpossibleException ex) {
            affichage.afficherRefusEmprunt(ex);
        } catch (BiblioException ex) {
            affichage.afficherErreur(ex.getMessage());
        }
    }

    private void tenterRetour(int idEmprunt) {
        try {
            Emprunt emprunt = empruntService.trouverParId(idEmprunt);
            long joursRetard = emprunt.joursDeRetard(empruntService.aujourdHui());
            long penalite = empruntService.retourner(idEmprunt);
            affichage.afficherRetourOk(idEmprunt, joursRetard, penalite);
        } catch (BiblioException ex) {
            affichage.afficherErreur(ex.getMessage());
        }
    }
}