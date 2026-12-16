package sn.l3gl.biblio.service.regle;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException.Motif;
import sn.l3gl.biblio.modele.Enseignant;
import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Memoire;

public class RegleAccesMemoires implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande) throws EmpruntImpossibleException {
        if (demande.document() instanceof Memoire) {
            boolean autorise = false;
            if (demande.adherent() instanceof Enseignant) {
                autorise = true;
            } else if (demande.adherent() instanceof Etudiant etudiant && etudiant.estEnMaster()) {
                autorise = true;
            }
            if (!autorise) {
                throw new EmpruntImpossibleException(
                        Motif.ACCES_REFUSE,
                        "Les mémoires sont réservés aux enseignants et aux étudiants de master"
                );
            }
        }
    }
}
