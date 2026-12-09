package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public class Livre extends Document implements Empruntable , AvecAuteur{

    public static final int DUREE_EMPRUNT_JOURS = 21;

    private final String auteur;
    private final String isbn;

    public Livre(String code, String titre, int annee, String auteur,
                 String isbn, int nbExemplaires) {
        super(code, titre, annee, nbExemplaires);
        if (auteur == null || auteur.isBlank()) {
            throw new DonneeInvalideException("L'auteur est obligatoire");
        }
        if (isbn == null || !isbn.matches("\\d{13}")) {
            throw new DonneeInvalideException("ISBN invalide (13 chiffres) : " + isbn);
        }
        this.auteur = auteur.trim();
        this.isbn = isbn;
    }

    @Override public String getType() { return "LIVRE"; }

    @Override public String getDescription() {
        return "Livre de " + auteur + " (ISBN " + isbn + ")";
    }

    @Override public int dureeMaxJours() { return DUREE_EMPRUNT_JOURS; }
    @Override public String getAuteur() { return auteur; }
    public String getIsbn() { return isbn; }
}
