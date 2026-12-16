package sn.l3gl.biblio.modele;

public class Revue extends Document{

    private final int numero;

    public Revue(String code, String titre, int annee, int numero, int nbExemplaires) {
        super(code, titre, annee, nbExemplaires);
        this.numero = numero;
    }

    @Override public String getType() { return "REVUE"; }

    @Override public String getDescription() {
        return "Revue n°" + numero + " - consultation sur place";
    }

    public int getNumero() { return numero; }
}
