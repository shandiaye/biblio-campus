package sn.l3gl.biblio.service.penalite;

import java.time.LocalDate;
import sn.l3gl.biblio.modele.Emprunt;

@FunctionalInterface
public interface PolitiquePenalite {
    long calculer(Emprunt emprunt, LocalDate date);

    static PolitiquePenalite aucune() {
        return (emprunt, date) -> 0L;
    }
}