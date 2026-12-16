package sn.l3gl.biblio.service.regle;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;

public record DemandeEmprunt(
        Adherent adherent,
        Document document,
        List<Emprunt> empruntsEnCours,
        LocalDate date
) {
    public DemandeEmprunt {
        Objects.requireNonNull(adherent, "L'adhérent ne peut pas être null");
        Objects.requireNonNull(document, "Le document ne peut pas être null");
        Objects.requireNonNull(empruntsEnCours, "La liste des emprunts en cours ne peut pas être null");
        Objects.requireNonNull(date, "La date ne peut pas être null");
        empruntsEnCours = List.copyOf(empruntsEnCours);
    }
}
