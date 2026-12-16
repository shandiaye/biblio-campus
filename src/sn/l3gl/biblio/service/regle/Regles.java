package sn.l3gl.biblio.service.regle;

import java.util.List;

public final class Regles {

    private Regles() {
    }

    public static List<RegleEmprunt> standard() {
        return List.of(
                new RegleAucunRetard(),
                new RegleDejaEmprunte(),
                new RegleQuota(),
                new RegleDisponibilite()
        );
    }

    public static List<RegleEmprunt> avecAccesMemoires() {
        return List.of(
                new RegleAucunRetard(),
                new RegleDejaEmprunte(),
                new RegleQuota(),
                new RegleDisponibilite(),
                new RegleAccesMemoires()
        );
    }
}
