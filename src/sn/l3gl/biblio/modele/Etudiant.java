package sn.l3gl.biblio.modele;

public class Etudiant extends Adherent {
    public static final int QUOTA = 3;

    private String niveau;

    public Etudiant(String matricule, String nom, String prenom,
                    String email, String niveau) {
        super(matricule, nom, prenom, email);
        this.niveau = niveau;
    }

    @Override public int getQuota() { return QUOTA; }
    @Override public String getType() { return "ETUDIANT"; }

    public boolean estEnMaster() {
        return niveau != null && niveau.startsWith("M");
    }

    public String getNiveau() { return niveau; }
}
