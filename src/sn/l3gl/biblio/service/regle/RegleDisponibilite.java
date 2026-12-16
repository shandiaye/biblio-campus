package sn.l3gl.biblio.service.regle;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException.Motif;

public class RegleDisponibilite implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande) throws EmpruntImpossibleException {
        if (!demande.document().estDisponible()) {
            throw new EmpruntImpossibleException(
                    Motif.INDISPONIBLE,
                    "« " + demande.document().getTitre() + " » : aucun exemplaire disponible"
            );
        }
    }
}