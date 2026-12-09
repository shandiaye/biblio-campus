package sn.l3gl.biblio.modele;

public class Enseignant extends Adherent{

    public static final int QUOTA = 5;

    private String departement;

    public Enseignant(String matricule, String nom, String prenom,
                      String email, String departement) {
        super(matricule, nom, prenom, email);
        this.departement = departement;
    }

    @Override public int getQuota() { return QUOTA; }
    @Override public String getType() { return "ENSEIGNANT"; }

    public String getDepartement() { return departement; }
}
