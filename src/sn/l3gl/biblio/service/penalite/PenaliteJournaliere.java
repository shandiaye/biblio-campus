package sn.l3gl.biblio.service.penalite;

import java.time.LocalDate;
import java.util.Objects;
import sn.l3gl.biblio.exception.DonneeInvalideException;
import sn.l3gl.biblio.modele.Emprunt;

public class PenaliteJournaliere implements PolitiquePenalite {

    private final long tarifParJour;

    public PenaliteJournaliere(long tarifParJour) {
        if (tarifParJour < 0) {
            throw new DonneeInvalideException("Le tarif journalier ne peut pas être négatif");
        }
        this.tarifParJour = tarifParJour;
    }

    @Override
    public long calculer(Emprunt emprunt, LocalDate date) {
        Objects.requireNonNull(emprunt, "L'emprunt ne peut pas être null");
        Objects.requireNonNull(date, "La date ne peut pas être null");
        long joursRetard = emprunt.joursDeRetard(date);
        return joursRetard * tarifParJour;
    }
}