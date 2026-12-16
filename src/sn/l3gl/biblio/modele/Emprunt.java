package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Emprunt {

    private Integer id; // null tant que l'emprunt n'est pas enregistré en base
    private final Adherent adherent;
    private final Document document;
    private final LocalDate dateEmprunt;
    private final LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective; // null = emprunt en cours

    public Emprunt(Adherent adherent, Document document,
                   LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this.adherent = Objects.requireNonNull(adherent, "adherent obligatoire");
        this.document = Objects.requireNonNull(document, "document obligatoire");
        this.dateEmprunt = Objects.requireNonNull(dateEmprunt, "dateEmprunt obligatoire");
        this.dateRetourPrevue = Objects.requireNonNull(dateRetourPrevue, "dateRetourPrevue obligatoire");
        if (dateRetourPrevue.isBefore(dateEmprunt)) {
            throw new DonneeInvalideException(
                    "La date de retour prévue précède la date d'emprunt");
        }
    }

    public boolean estEnCours() {
        return dateRetourEffective == null;
    }

    public boolean estEnRetard(LocalDate jour) {
        return estEnCours() && jour.isAfter(dateRetourPrevue);
    }

    public long joursDeRetard(LocalDate jour) {
        LocalDate reference = estEnCours() ? jour : dateRetourEffective;
        return Math.max(0, ChronoUnit.DAYS.between(dateRetourPrevue, reference));
    }

    public void marquerRetour(LocalDate jour) {
        Objects.requireNonNull(jour, "jour obligatoire");
        if (!estEnCours()) {
            throw new IllegalStateException(
                    "L'emprunt n°" + id + " a déjà été clos le " + dateRetourEffective);
        }
        this.dateRetourEffective = jour;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Adherent getAdherent() { return adherent; }
    public Document getDocument() { return document; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
}
