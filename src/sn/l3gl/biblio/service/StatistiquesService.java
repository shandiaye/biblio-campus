package sn.l3gl.biblio.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.modele.Emprunt;

public class StatistiquesService {

    private final EmpruntDao empruntDao;

    public StatistiquesService(EmpruntDao empruntDao) {
        this.empruntDao = Objects.requireNonNull(empruntDao);
    }

    public Map<String, Long> topDocumentsEmpruntes(int limite) {
        Map<String, Long> comptes = empruntDao.trouverTous().stream()
                .collect(Collectors.groupingBy(
                        e -> e.getDocument().getTitre(),
                        Collectors.counting()
                ));

        return comptes.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(Math.max(0, limite))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    public Map<String, Long> empruntsParTypeAdherent() {
        return empruntDao.trouverTous().stream()
                .collect(Collectors.groupingBy(
                        e -> e.getAdherent().getType(),
                        Collectors.counting()
                ));
    }

    public long nombreAdherentsEnRetard(LocalDate dateReference) {
        return empruntDao.trouverEnCours().stream()
                .filter(e -> e.estEnRetard(dateReference))
                .map(e -> e.getAdherent().getMatricule())
                .distinct()
                .count();
    }

    public double tauxRetourALHeure() {
        List<Emprunt> empruntsClotures = empruntDao.trouverTous().stream()
                .filter(e -> !e.estEnCours())
                .toList();
        if (empruntsClotures.isEmpty()) {
            return 0.0;
        }
        long aLHeure = empruntsClotures.stream()
                .filter(e -> !e.getDateRetourEffective().isAfter(e.getDateRetourPrevue()))
                .count();
        return (double) aLHeure / empruntsClotures.size();
    }
}
