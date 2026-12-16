package sn.l3gl.biblio.service.regle;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;

@FunctionalInterface
public interface RegleEmprunt {
    void verifier(DemandeEmprunt demande) throws EmpruntImpossibleException;
}
