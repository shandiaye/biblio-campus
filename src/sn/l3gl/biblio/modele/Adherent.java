package sn.l3gl.biblio.modele;
import java.util.Objects;
import java.util.regex.Pattern;
import sn.l3gl.biblio.exception.DonneeInvalideException;

public abstract class Adherent {

    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final String matricule;
    private String nom;
    private String prenom;
    private String email;

    protected Adherent(String matricule, String nom, String prenom, String email) {
        if (matricule == null || matricule.isBlank()) {
            throw new DonneeInvalideException("Le matricule est obligatoire");
        }
        this.matricule = matricule.trim().toUpperCase();
        setNom(nom);
        setPrenom(prenom);
        setEmail(email);
    }

    public abstract int getQuota();
    public abstract String getType();

    public final void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new DonneeInvalideException("Le nom est obligatoire");
        }
        this.nom = nom.trim();
    }

    public final void setPrenom(String prenom) {
        if (prenom == null || prenom.isBlank()) {
            throw new DonneeInvalideException("Le prénom est obligatoire");
        }
        this.prenom = prenom.trim();
    }

    public final void setEmail(String email) {
        if (email == null || !EMAIL.matcher(email).matches()) {
            throw new DonneeInvalideException("Email invalide : " + email);
        }
        this.email = email.toLowerCase();
    }

    public String getNomComplet() {
        return prenom + " " + nom.toUpperCase();
    }

    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Adherent autre)) return false;
        return matricule.equals(autre.matricule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricule);
    }

    @Override
    public String toString() {
        return getType() + " " + matricule + " - " + getNomComplet();
    }
}
