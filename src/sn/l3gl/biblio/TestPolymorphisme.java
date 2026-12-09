package sn.l3gl.biblio;

import sn.l3gl.biblio.modele.*;

import java.util.List;

public class TestPolymorphisme {

    public static void main(String[] args) {
        List<Document> fonds = List.of(
                new Livre("L001", "Clean Code", 2008, "Robert C. Martin", "9780132350884", 3),
                new Memoire("M001", "Application de gestion des inscriptions en ligne",
                        2025, "Moustapha Gueye", "Génie Logiciel"),
                new Revue("R001", "Communications of the ACM", 2025, 11, 1)
        );

        for (Document d : fonds) {
            System.out.println(d.getType() + " : " + d.getDescription());
        }

        long nb = fonds.stream().filter(d -> d instanceof Empruntable).count(); //.stream().filter(...).count() : un stream est une suite d'éléments qu'on traite en chaîne. filter garde ceux qui répondent à la condition. count() les compte. d -> d instanceof Empruntable veut dire : « pour chaque d, garde-le s'il est empruntable ».
        System.out.println("Documents empruntables : " + nb);
    }
}
