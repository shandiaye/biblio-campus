package sn.l3gl.biblio.dao.memoire;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.modele.Adherent;

public class AdherentDaoMemoire implements AdherentDao {

    private final TreeMap<String, Adherent> adherents = new TreeMap<>();

    private static String normaliserId(String matricule) {
        return Objects.requireNonNull(matricule, "Le matricule ne peut pas être null")
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    @Override
    public void ajouter(Adherent adherent) {
        Objects.requireNonNull(adherent, "L'adhérent ne peut pas être null");
        adherents.put(normaliserId(adherent.getMatricule()), adherent);
    }

    @Override
    public Optional<Adherent> trouverParId(String matricule) {
        if (matricule == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(adherents.get(normaliserId(matricule)));
    }

    @Override
    public List<Adherent> trouverTous() {
        List<Adherent> copie = new ArrayList<>(adherents.values());
        copie.sort(Comparator.comparing(Adherent::getNom, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Adherent::getPrenom, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Adherent::getMatricule));
        return List.copyOf(copie);
    }

    @Override
    public boolean modifier(Adherent adherent) {
        Objects.requireNonNull(adherent, "L'adhérent ne peut pas être null");
        String cle = normaliserId(adherent.getMatricule());
        if (!adherents.containsKey(cle)) {
            return false;
        }
        adherents.put(cle, adherent);
        return true;
    }

    @Override
    public boolean supprimer(String matricule) {
        if (matricule == null) {
            return false;
        }
        return adherents.remove(normaliserId(matricule)) != null;
    }
}