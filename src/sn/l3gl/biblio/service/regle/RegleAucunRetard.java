package sn.l3gl.biblio.service.regle;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException.Motif;

public class RegleAucunRetard implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande) throws EmpruntImpossibleException {
        boolean aUnRetard = demande.empruntsEnCours().stream()
                .anyMatch(e -> e.estEnRetard(demande.date()));
        if (aUnRetard) {
            throw new EmpruntImpossibleException(
                    Motif.RETARD_NON_REGLE,
                    demande.adherent().getNomComplet() + " doit d'abord rendre ses documents en retard"
            );
        }
    }
}