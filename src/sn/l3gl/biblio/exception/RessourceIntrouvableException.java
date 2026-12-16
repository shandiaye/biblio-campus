package sn.l3gl.biblio.exception;

public class RessourceIntrouvableException extends BiblioException { //Elle sert quand un adhérent, un document ou un emprunt n'existe pas

    public RessourceIntrouvableException(String typeRessource, Object identifiant) {
        super(typeRessource + " introuvable : " + identifiant);
    }
}
