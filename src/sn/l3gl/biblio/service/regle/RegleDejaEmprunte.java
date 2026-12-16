package sn.l3gl.biblio.service.regle;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException.Motif;

public class RegleDejaEmprunte implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande) throws EmpruntImpossibleException {
        boolean dejaEmprunte = demande.empruntsEnCours().stream()
                .anyMatch(e -> e.getDocument().equals(demande.document()));
        if (dejaEmprunte) {
            throw new EmpruntImpossibleException(
                    Motif.DEJA_EMPRUNTE,
                    demande.adherent().getNomComplet() + " a déjà « " + demande.document().getTitre() + " »"
            );
        }
    }
}
