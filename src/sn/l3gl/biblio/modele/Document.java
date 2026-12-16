package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

import java.time.Year;
import java.util.Objects;

public abstract class Document implements  Comparable<Document> {
    private final String code;
    private String titre;
    private int annee;
    private final int nbExemplaires;
    private int exemplairesDisponibles;

    protected Document(String code, String titre, int annee, int nbExemplaires) {
        if (code == null || code.isBlank()) {
            throw new DonneeInvalideException("Le code est obligatoire");
        }
        if (nbExemplaires < 1) {
            throw new DonneeInvalideException("Il faut au moins 1 exemplaire");
        }
        this.code = code.trim().toUpperCase();
        setTitre(titre);
        setAnnee(annee);
        this.nbExemplaires = nbExemplaires;
        this.exemplairesDisponibles = nbExemplaires;
    }

    public abstract String getType();
    public abstract String getDescription();

    public boolean estDisponible() {
        return exemplairesDisponibles > 0;
    }

    public void sortirExemplaire() {
        if (exemplairesDisponibles == 0) {
            throw new IllegalStateException("Aucun exemplaire disponible pour " + code);
        }
        exemplairesDisponibles--;
    }

    public void rentrerExemplaire() {
        if (exemplairesDisponibles == nbExemplaires) {
            throw new IllegalStateException("Tous les exemplaires sont déjà rentrés pour " + code);
        }
        exemplairesDisponibles++;
    }

    public final void setTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new DonneeInvalideException("Le titre est obligatoire");
        }
        this.titre = titre.trim();
    }

    public final void setAnnee(int annee) {
        int anneeCourante = Year.now().getValue();
        if (annee < 1450 || annee > anneeCourante) {
            throw new DonneeInvalideException("Année invalide : " + annee);
        }
        this.annee = annee;
    }

    public void setExemplairesDisponibles(int disponibles) {
        if (disponibles < 0 || disponibles > nbExemplaires) {
            throw new DonneeInvalideException("Exemplaires disponibles invalides : " + disponibles);
        }
        this.exemplairesDisponibles = disponibles;
    }

    public String getCode() { return code; }
    public String getTitre() { return titre; }
    public int getAnnee() { return annee; }
    public int getNbExemplaires() { return nbExemplaires; }
    public int getExemplairesDisponibles() { return exemplairesDisponibles; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Document autre)) return false;
        return code.equals(autre.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public int compareTo(Document autre) {
        return code.compareTo(autre.code);
    }

    @Override
    public String toString() {
        return String.format("[%-7s] %s - %s (%d) %d/%d dispo",
                getType(), code, titre, annee, exemplairesDisponibles, nbExemplaires);
    }
}
