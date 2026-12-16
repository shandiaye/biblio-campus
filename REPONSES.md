# REPONSES.md

## Partie 1

**Q1. Pourquoi Document est-elle abstraite ?**
Un « document » générique n'existe pas dans la réalité : c'est toujours un livre, un mémoire ou une revue. Rendre la classe abstraite interdit de créer un document sans type (new Document(...) ne compile pas). Elle factorise ce qui est commun (code, titre, année, stock) et oblige chaque sous-classe à définir getType() et getDescription(). Une classe concrète aurait permis des objets incomplets, avec un type nul ou bidon, impossibles à ranger dans la colonne `type` de la base.

**Q2. Pourquoi Empruntable est-elle une interface ?**
Java n'autorise l'héritage que d'une seule classe. Livre hérite déjà de Document : il ne pourrait pas hériter aussi d'une classe DocumentEmpruntable. Empruntable et AvecAuteur sont des capacités transversales : Livre et Memoire les ont, Revue ne les a pas. Une classe peut implémenter plusieurs interfaces, donc c'est le bon outil.

**Q3. Pourquoi setTitre et setAnnee sont-elles final ?**
Le constructeur de Document les appelle. Si une sous-classe pouvait les redéfinir, sa version s'exécuterait avant que les attributs de la sous-classe soient initialisés (objet à moitié construit) : risque de NullPointerException ou de valeurs par défaut inattendues. `final` interdit la redéfinition.

**Q4. Pourquoi compareTo doit-il être cohérent avec equals ?**
TreeSet et TreeMap considèrent deux éléments comme identiques quand compareTo renvoie 0, alors que HashSet utilise equals. Si les deux ne sont pas d'accord, la même collection se comporte différemment selon son type. Dans un TreeSet trié par titre seul, deux livres différents ayant le même titre auraient compareTo = 0 : le second serait pris pour un doublon et ne serait jamais ajouté.

Pour la propagation Je pensais que fin du main s'afficherait, mais l'ArithmeticException n'est attrapée par aucun catch : elle abandonne a puis main, et le programme s'arrête. »

## Partie 2

### Exercice 2.3 - Propagation

**Ma prédiction :**
finally de b
résultat = 2
fin de a(5)
finally de b
a capture : x négatif
fin de a(-1)
finally de b
fin de a(0)
fin du main

**Sortie réelle :**
finally de b
résultat = 2
fin de a(5)
finally de b
a capture : x négatif
fin de a(-1)
finally de b
Exception in thread "main" java.lang.ArithmeticException: / by zero
at sn.l3gl.biblio.Propagation.c(Propagation.java:10)
at sn.l3gl.biblio.Propagation.b(Propagation.java:15)
at sn.l3gl.biblio.Propagation.a(Propagation.java:23)
at sn.l3gl.biblio.Propagation.main(Propagation.java:33)

**Explication des écarts :**
- a(5) : aucun écart. c renvoie 2, le finally de b s'exécute avant que a n'affiche le résultat.
- a(-1) : aucun écart. c lance une DonneeInvalideException, b exécute son finally sans l'attraper, a l'attrape et affiche son message, puis continue jusqu'à « fin de a(-1) ».
- a(0) : écart. Je pensais que « fin de a(0) » et « fin du main » s'afficheraient. Or 10 / 0 lance une ArithmeticException, pas une DonneeInvalideException : le catch de a ne correspond pas. L'exception n'est attrapée nulle part, elle abandonne a (la ligne « fin de a(0) » n'est pas exécutée), puis main, et le programme s'arrête avec la pile d'appels. Le finally de b, lui, s'exécute quand même.