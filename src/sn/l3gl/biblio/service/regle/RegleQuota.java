package sn.l3gl.biblio.service.regle;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException.Motif;

public class RegleQuota implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande) throws EmpruntImpossibleException {
        int quota = demande.adherent().getQuota();
        int enCours = demande.empruntsEnCours().size();
        if (enCours >= quota) {
            throw new EmpruntImpossibleException(
                    Motif.QUOTA_ATTEINT,
                    demande.adherent().getNomComplet() + " a atteint son quota de " + quota + " emprunts"
            );
        }
    }
}