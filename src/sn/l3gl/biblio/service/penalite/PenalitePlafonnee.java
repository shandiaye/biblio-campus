package sn.l3gl.biblio.service.penalite;

import java.time.LocalDate;
import java.util.Objects;
import sn.l3gl.biblio.exception.DonneeInvalideException;
import sn.l3gl.biblio.modele.Emprunt;

public class PenalitePlafonnee implements PolitiquePenalite {

    private final PolitiquePenalite base;
    private final long plafond;

    public PenalitePlafonnee(PolitiquePenalite base, long plafond) {
        this.base = Objects.requireNonNull(base, "La politique de base ne peut pas être null");
        if (plafond < 0) {
            throw new DonneeInvalideException("Le plafond ne peut pas être négatif");
        }
        this.plafond = plafond;
    }

    @Override
    public long calculer(Emprunt emprunt, LocalDate date) {
        long montant = base.calculer(emprunt, date);
        return Math.min(montant, plafond);
    }
}
