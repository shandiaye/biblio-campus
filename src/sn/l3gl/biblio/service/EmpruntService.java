package sn.l3gl.biblio.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.exception.BiblioException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.EmpruntImpossibleException.Motif;
import sn.l3gl.biblio.exception.RessourceIntrouvableException;
import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.modele.Empruntable;
import sn.l3gl.biblio.service.penalite.PolitiquePenalite;
import sn.l3gl.biblio.service.regle.DemandeEmprunt;
import sn.l3gl.biblio.service.regle.RegleEmprunt;

public class EmpruntService {

    private final AdherentDao adherentDao;
    private final DocumentDao documentDao;
    private final EmpruntDao empruntDao;
    private final List<RegleEmprunt> regles;
    private final PolitiquePenalite politiquePenalite;
    private final Clock horloge;

    public EmpruntService(AdherentDao adherentDao,
                          DocumentDao documentDao,
                          EmpruntDao empruntDao,
                          List<RegleEmprunt> regles,
                          PolitiquePenalite politiquePenalite,
                          Clock horloge) {
        this.adherentDao = Objects.requireNonNull(adherentDao);
        this.documentDao = Objects.requireNonNull(documentDao);
        this.empruntDao = Objects.requireNonNull(empruntDao);
        this.regles = List.copyOf(Objects.requireNonNull(regles));
        this.politiquePenalite = Objects.requireNonNull(politiquePenalite);
        this.horloge = Objects.requireNonNull(horloge);
    }

    public LocalDate aujourdHui() {
        return LocalDate.now(horloge);
    }

    public Emprunt trouverParId(int idEmprunt) throws RessourceIntrouvableException {
        return empruntDao.trouverParId(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("Emprunt", idEmprunt));
    }

    public Emprunt emprunter(String matricule, String codeDocument)
            throws RessourceIntrouvableException, EmpruntImpossibleException {
        Adherent adherent = adherentDao.trouverParId(matricule)
                .orElseThrow(() -> new RessourceIntrouvableException("Adhérent", matricule));
        Document document = documentDao.trouverParId(codeDocument)
                .orElseThrow(() -> new RessourceIntrouvableException("Document", codeDocument));

        if (!(document instanceof Empruntable empruntable)) {
            throw new EmpruntImpossibleException(
                    Motif.NON_EMPRUNTABLE,
                    "« " + document.getTitre() + " » se consulte uniquement sur place"
            );
        }

        LocalDate date = aujourdHui();
        List<Emprunt> enCours = empruntDao.trouverEnCoursParAdherent(matricule);
        DemandeEmprunt demande = new DemandeEmprunt(adherent, document, enCours, date);

        for (RegleEmprunt regle : regles) {
            regle.verifier(demande);
        }

        LocalDate dateRetourPrevue = empruntable.dateRetourPrevue(date);
        Emprunt emprunt = new Emprunt(adherent, document, date, dateRetourPrevue);
        empruntDao.enregistrerEmprunt(emprunt);
        return emprunt;
    }

    public long retourner(int idEmprunt) throws BiblioException {
        Emprunt emprunt = empruntDao.trouverParId(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("Emprunt", idEmprunt));

        if (!emprunt.estEnCours()) {
            throw new BiblioException(
                    "L'emprunt n°" + idEmprunt + " a déjà été clos le " + emprunt.getDateRetourEffective()
            );
        }

        LocalDate date = aujourdHui();
        emprunt.marquerRetour(date);
        empruntDao.enregistrerRetour(emprunt);
        return politiquePenalite.calculer(emprunt, date);
    }

    public List<Emprunt> empruntsEnRetard() {
        LocalDate date = aujourdHui();
        return empruntDao.trouverEnCours().stream()
                .filter(e -> e.estEnRetard(date))
                .sorted(Comparator.comparingLong((Emprunt e) -> e.joursDeRetard(date)).reversed()
                        .thenComparingInt(Emprunt::getId))
                .toList();
    }

    public long penaliteEstimee(Emprunt emprunt) {
        Objects.requireNonNull(emprunt, "L'emprunt ne peut pas être null");
        return politiquePenalite.calculer(emprunt, aujourdHui());
    }
}

