# Historique des prompts

Ce document retrace les principales demandes adressees aux assistants Copilot, Antigravity et Claude pendant le developpement. Il utilise le format suivant :

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |

## Prompts Copilot

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Ajouter les modifications au depot Git | Copilot | Ajouter les modifications sur Git et fournir un message de commit. | Commit des rencontres funebres sur la branche `feeat/rencontres-funebres`, avec le message `feat(): ajouter les rencontres funèbres`. | Conserve l'ensemble des changements fonctionnels dans un commit explicite. |
| Configurer l'integration continue | Copilot | Expliquer et ajouter Travis CI a un projet Java avec Maven. | Creation de `.travis.yml` avec Java 25, Ubuntu Noble et `mvn clean verify`. | Automatise la compilation, les tests et la verification JaCoCo. |
| Fournir le guide Travis CI | Copilot | Expliquer comment fonctionne Travis CI avec cette configuration. | Activation du depot, push GitHub, lancement automatique du build et lecture du statut. | Permet de comprendre les pre-requis et les etapes d'utilisation. |
| Produire la documentation du projet | Copilot | Creer `lisez-moi.md`, `guide-utilisation.md` et `prompts.md`, en documentant le projet, son utilisation, ses versions et les prompts. | Ajout des trois fichiers Markdown dans une branche documentaire. | Centralise l'introduction, l'installation, l'utilisation et l'historique des demandes. |

## Prompts Antigravity

### Session du 03/12/2026 au 04/12/2026 — Lycanthropes, meutes, hierarchie et mode apprentissage

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Afficher les caracteristiques du lycanthrope | Antigravity | Ajouter une methode pour afficher les caracteristiques du lycanthrope. | Implementation de `toString()` dans `Lycanthrope.java` et verification avec `mvn test`. | Permet d'inspecter facilement l'etat d'un lycanthrope. |
| Implementer la meute et la hierarchie | Antigravity | Creer `Meute` (couple alpha, lycanthropes, affichage, ajout/suppression, declaration d'omegas) et l'ordre des rangs grecs. | Creation initiale de `Meute` et de l'enum `RangDomination` avec la hierarchie de alpha a omega. | Pose la structure de gestion des meutes et des rangs. |
| Exclure `skills/` de Git | Antigravity | Ne pas pousser le dossier `skills` sur Git. | Ajout de `skills/` dans `.gitignore`. | Garde la configuration locale des skills hors du depot distant. |
| Reinitialiser et activer le mode apprentissage | Antigravity | Retablir l'etat precedent puis configurer l'assistant en mode tuteur qui explique sans donner directement la solution. | Restauration des fichiers modifies et creation de `skills/mode-apprentissage/SKILL.md`. | Permet un accompagnement pedagogique pas a pas sur le code Java. |
| Concevoir `toString()` dans `Lycanthrope` et `Meute` | Antigravity | Verifier le choix de redefinir `toString()` dans `Lycanthrope` et d'ajouter deux affichages dans `Meute` (meute + membres) via `meute.getNom()`. | Validation de la redefinition `@Override` et explication du risque de recursion infinie evite grace a `getNom()`. | Evite les `StackOverflowError` et separe l'affichage synthese/detail. |
| Choisir et ecrire l'enum `RangHierarchie` | Antigravity | Choisir entre `enum` et `record` pour la hierarchie, lister les 24 lettres grecques, diagnostiquer l'erreur de constructeur et verifier le code. | Fourniture des constantes `ALPHA` a `OMEGA`, explication du constructeur d'enum et correction de `RangHierarchie.java`. | Modelise proprement et sans erreur de compilation les 24 rangs grecs. |
| Comprendre `Set`, `HashSet` et la recherche de femelle alpha | Antigravity | Expliquer la difference `Set` / `HashSet`, l'unicite d'instance, le parcours d'un `Set` et l'algorithme de recherche de la meilleure femelle. | Explication contrat vs implementation, `hashCode()`/`equals()`, boucle `for-each` et recherche de maximum filtre pour `choisirNouvelleLycanthropeAlpha()`. | Permet d'ecrire la selection du couple alpha sans doublons ni erreurs de logique. |
| Gerer les omegas, surcharges et loups solitaires | Antigravity | Verifier la declaration des omegas, suivre `nbOmegas`, surcharger le constructeur de `Meute` et gerer les erreurs/loups solitaires (`meute == null`). | Utilisation d'un compteur `nbOmegas` mis a jour par `checkNbOmega()`, surcharge de constructeurs et centralisation des validations. | Garantit la presence d'un omega et gere proprement les loups hors meute. |
| Tirer un rang aleatoire dans un `enum` | Antigravity | Obtenir la longueur d'un enum et corriger l'erreur sur `nextInt(1, RangHierarchie.values().length - 1)`. | Explication de `.values().length` et du fait que la borne superieure de `nextInt` est exclue. | Corrige le tirage aleatoire des rangs intermediaires sans exclure l'avant-dernier rang. |
| Proteger le rang du couple alpha et migrer vers `RangHierarchie` | Antigravity | Eviter que le couple alpha perde son rang, decrementer `nbOmegas` lors d'une suppression, migrer vers `RangHierarchie` et relire le code. | Migration complete vers `RangHierarchie`, protection du couple alpha, mise a jour du compteur apres suppression et validations successives. | Stabilise la gestion des rangs et de la meute avant les tests. |

### Session du 04/12/2026 — Tests unitaires du couple alpha

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Creer `CoupleAlphaTest` | Antigravity | Creer la classe de tests unitaires `CoupleAlphaTest` et tester le couple alpha. | Creation de `CoupleAlphaTest.java` avec tests unitaires sur la constitution et les regles du couple alpha. | Verifie automatiquement le comportement du couple alpha via JUnit 5. |

### Session du 05/12/2026 — Domination, soumission, relegations et reproduction

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Clarifier les regles de domination et le test du dernier membre | Antigravity | Implementer les criteres de domination/relegation, eviter un dictionnaire redondant et clarifier l'enonce a partir de captures du TD. | Explication du principe *Single Source of Truth*, compromis parcours vs `Map`, et distinction entre tentative de domination et relegation naturelle. | Clarifie les regles metier et simplifie la structure de donnees. |
| Mettre en place la relegation en cascade | Antigravity | Gerer l'attente de relegation du dernier de son rang/sexe, les seuils, la boucle en cascade et le drapeau booleen de relegation. | Extraction de `estSousSeuilReleguation()`, retour booleen dans `relegation()` et boucle `do-while` dans `updateRelegations()`. | Debloque automatiquement les relegations en attente quand un autre loup rejoint ou change de rang. |
| Calculer la force moyenne et exclure le loup omega | Antigravity | Corriger le tirage d'impetuosite (`nextFloat`, modulo), eviter les effets de bord dans les setters et surcharger `moyenneImpetuosite()`. | Surcharge `moyenneImpetuosite(Lycanthrope exclu)`, tirage borne avec `nextFloat() * moyenne` et nettoyage des setters. | Garantit qu'un omega a une force inferieure a la moyenne du reste de la meute. |
| Tester domination et soumission | Antigravity | Creer `TestLycanthropeDominationSoumission` pour tester les fonctionnalites de domination et soumission. | Generation de la classe de tests `TestLycanthropeDominationSoumission.java` et execution de `mvn test`. | Couvre les cas nominaux et limites de domination, soumission et relegation. |
| Renouveler le couple alpha et gerer la reproduction | Antigravity | Creer un nouveau couple alpha lors d'une domination sur l'alpha, corriger `peutDominer`, ajouter les bebes et expliquer le Garbage Collector vs `clone()`. | Implementation de `nouveauCoupleAlpha()`, `peutDominer()`, `ajouterUnBebe()` et suppression de `Cloneable`/`clone()`. | Complete le cycle de vie hierarchique et la reproduction du couple alpha. |
| Tester la reproduction dans `CoupleAlphaTest` | Antigravity | Ajouter les tests unitaires pour le couple alpha (naissances et rangs). | Ajout des tests de reproduction et de conservation des rangs alpha dans `CoupleAlphaTest.java`. | Verifie la creation des bebes et la stabilite du couple alpha. |

### Session du 07/12/2026 — Conception du pattern Observateur

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Concevoir le pattern Observateur pour les evenements et farces | Antigravity | Concevoir sans code l'architecture Observateur pour `LutinFarceur` : role du batiment, des personnages et gestion des reactions via `reagirEvenement` sans `instanceof` ni `try/catch`. | Definition de `Batiment` comme `Observable` et de `Personnage` comme `Observateur`, avec surcharges `reagirEvenement(...)` dans `Personnage` redéfinies dans les sous-classes. | Etablit une architecture extensible avant l'implementation des evenements. |

### Session du 09/12/2026 — Refactorisation anglaise, evenements, colonies, solitaires, hurlements et rencontres funebres

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Corriger les erreurs de compilation | Antigravity | Regler les erreurs de compilation restantes apres la traduction partielle. | Mise a jour des references dans le code principal et les tests (`Food.java`, etc.) jusqu'a reussite de `mvn test`. | Restaure un build propre et compilable. |
| Traduire le projet en anglais et adapter `pom.xml` | Antigravity | Traduire tout ce qui reste en francais, supprimer le dossier `brandon/` s'il est vide et adapter `pom.xml`. | Traduction complete du code et des tests en anglais, suppression de `brandon/` et mise a jour de `pom.xml`. | Unifie la base de code en anglais et standardise la structure Maven. |
| Implementer le systeme d'evenements et d'observateurs | Antigravity | Implementer en anglais les evenements avec abonnement des personnages a l'entree d'un batiment et desabonnement a la sortie. | Creation de `Observer<E>`, integration dans `Observable` / `Building` / `Character` et tests associes. | Automatise la notification des personnages presents dans un batiment. |
| Implementer les lutins farceurs (`Pixie` / `Prank`) | Antigravity | Permettre aux lutins de se transformer en lutins farceurs avec farces illimitees (lait magique, soupe au bas, etc.) modifiant la magie de Noel. | Mise a jour de `Pixie`, ajout de `Prank` et verification via `PixiePrankTest`. | Ajoute la mecanique des farces et leur impact sur la magie de Noel. |
| Ajouter la saison des amours, les zones et les lieux | Antigravity | Ajouter l'evenement saison des amours (`MatingSeason`) pour l'accouplement ainsi que les classes `Zone` et `Place` avec capacite de batiments. | Creation de `MatingSeason`, `Zone`, `Place`, integration avec `Pack`/`Werewolf` et tests dans `MatingSeasonAndVillageTest`. | Encadre la reproduction des lycanthropes et structure la geographie du village. |
| Ajouter les colonies de meutes (`Colony`) | Antigravity | Creer `Colony` contenant des meutes (une seule meute par lieu, une seule colonie par zone) et afficher tous les lycanthropes des meutes. | Creation de `Colony` avec contraintes sur `Place`/`Zone`, ajout de `showWerewolves()` et tests dans `ColonyTest`. | Enforce les regles territoriales et fournit une vue d'ensemble des colonies. |
| Implementer les lycanthropes solitaires | Antigravity | Gerer la dispersion des alphas/omegas en solitaires (sans rang), la formation d'une nouvelle meute lors d'une rencontre et la probabilite de dispersion apres echec contre alpha. | Ajout de `solitaryDispersionChance`, gestion de l'etat solitaire dans `Werewolf`/`Place` et tests dans `SolitaryWerewolfTest`. | Permet le renouvellement et l'emergence de nouvelles meutes. |
| Implementer les hurlements et resoudre les conflits sur `charater` | Antigravity | Implementer les hurlements audibles partout (appartenance sans recursivite, domination, soumission, agressivite), exclure les solitaires et resoudre les conflits de fusion sur `charater`. | Creation de `Howl` et `HowlChannel`, implementation des reponses non recursives dans `Werewolf`, tests (`HowlTest`, `WerewolfHowlTest`) et resolution des conflits Git. | Complete la communication entre lycanthropes et debloque la branche `charater`. |
| Resoudre les conflits sur `feat/nourriture` | Antigravity | Corriger les conflits de fusion sur la branche `feat/nourriture`. | Fusion propre de `Food.java` en anglais avec les 6 aliments et leurs valeurs nutritives. | Integre la fonctionnalite nourriture sans regression. |
| Implementer les rencontres funebres (`FuneralMeeting`) | Antigravity | Implementer les rencontres funebres uniques (predation des humanoides endormis, deplacement conditionnel des lycanthropes, chute de magie si temoins). | Implementation de `FuneralMeeting.java`, integration aux evenements/personnages et ajout de tests unitaires. | Ajoute la gestion complete des rencontres funebres. |
| Demander l'ajout et le commit Git | Antigravity | Ajouter les modifications sur Git et fournir le message de commit. | Demande interrompue avant execution complete, puis reprise et finalisee avec Copilot (voir section Copilot). | Trace la transition vers Copilot pour le commit final de la branche. |

### Session du 10/12/2026 — Consolidation de l'historique des prompts

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Documenter l'ensemble des prompts du projet | Antigravity | Recuperer la liste des prompts depuis le debut du projet et les mettre dans `prompts.md`. | Extraction chronologique des 6 sessions Antigravity depuis les journaux de conversation et mise a jour de `prompts.md`. | Fournit un historique complet et fidele de tous les prompts utilises sur le projet. |

### Session du 10/12/2026 — Integration continue avec Jenkins et Docker

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Remplacer Travis CI par Jenkins | Antigravity | Configurer l'integration continue avec Jenkins a la place de Travis CI. | Creation de `Jenkinsfile` (pipeline declaratif verifiant Java/Maven, executant `mvn -B clean verify`, publiant JUnit et archivant JaCoCo + `.jar`). | Automatise la compilation, les tests et la couverture dans Jenkins. |
| Conteneuriser et preconfigurer Jenkins | Antigravity | Creer un Docker completement configure pour Jenkins et documenter la procedure dans le guide. | Creation de `docker-compose.yml`, `docker/jenkins/Dockerfile` (Temurin JDK 25 + Maven 3.9.11), `plugins.txt`, `jenkins.yaml` (JCasC + jobs `ProjetPereNoel-Local` et `ProjetPereNoel-GitHub`) et mise a jour de `guide-utilisation.md`. | Permet de demarrer un Jenkins pret a l'emploi en une commande sans configuration manuelle. |
| Installer Docker et adapter `.gitignore` | Antigravity | Installer Docker sur la machine et mettre a jour `.gitignore`. | Installation de `moby-engine`, `docker-cli` et `docker-compose`, demarrage du service Docker et du conteneur Jenkins, verification HTTP `200`, et ajout des regles Docker/Jenkins dans `.gitignore`. | Rend l'environnement Docker operationnel localement et evite de versionner les fichiers locaux. |
| Tester le pipeline Jenkins | Antigravity | Expliquer comment tester la chaine Jenkins et Docker mise en place. | Procedure pas a pas : commit du `Jenkinsfile`, connexion sur `http://localhost:8080`, lancement de `ProjetPereNoel-Local` et verification de la console, des tests JUnit et des artefacts JaCoCo. | Permet de valider facilement l'execution de bout en bout du pipeline CI. |

## Prompts Claude (Hana)

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Modeliser les aliments | Claude | Quelle structure choisir en Java pour representer les six aliments et leur valeur nutritive ? | Creation d'une classe `Food` avec des constantes `static final` (`Food.COOKIE`, `Food.CANDY`...) et un booleen pour identifier les friandises. | Simplifie la gestion et la comparaison des aliments. |
| Gerer les actions du Pere Noel | Claude | Ma methode `transferCharacter()` dans `SantaClaus` risque-t-elle d'autoriser des deplacements incoherents ? | Ajout de controles pour verifier que les batiments different, que le personnage est bien present au depart et que `welcomeCharacter()` valide la capacite. | Evite les transferts invalides entre batiments. |
| Gerer la fonte du bonhomme de neige | Claude | Comment suivre le nombre de tours passes en interieur sans alourdir la hierarchie des personnages ? | Ajout d'un compteur dedie de tours passes a l'interieur directement sur le bonhomme de neige. | Respecte les regles de fonte imposees par l'enonce. |
| Comprendre les types scelles | Claude | Dans quels cas utiliser `sealed` et `permits` pour verrouiller l'heritage des personnages ? | Declaration des classes `Humanoids` et `Creature` en `sealed` avec `permits`, et passage des sous-classes en `final`. | Encadre strictement les sous-types autorises. |
| Gerer le thread de la tour de l'horloge | Claude | Comment faire tourner la tour de l'horloge a intervalle regulier en arriere-plan sans bloquer le deroulement du jeu ? | Execution de l'horloge dans un thread separe cadence avec `Thread.sleep()`. | Permet de faire avancer le temps en parallele de la boucle principale. |
| Identifier les cas limites des personnages | Claude | J'ai ecrit les tests nominaux des personnages, quels cas limites dois-je ajouter sous JUnit ? | Liste des comportements particuliers et cas d'erreur a couvrir pour chaque classe. | Renforce la couverture des tests unitaires. |
| Resoudre des erreurs apres un merge | Claude | J'ai plusieurs erreurs de compilation depuis la fusion des branches, d'ou viennent ces conflits ? | Identification des methodes dupliquees et des signatures divergentes a aligner. | Debloque rapidement la compilation du projet. |
| Completer la simulation | Claude | Relire l'enonce et m'aider a completer les fonctionnalites manquantes dans la simulation. | Identification des elements manquants et propositions pour la boucle du temps, les conditions de fin de partie, les activites des batiments, les rencontres funebres et les farces. | Permet de verifier et completer la simulation. |
| Factoriser les tests sur les aliments | Claude | Comment tester les six valeurs nutritives dans `FoodTest` sans dupliquer six fois le meme bloc de code ? | Verification systematique des valeurs attendues pour chaque constante d'aliment. | Evite la repetition dans les assertions de `FoodTest`. |
| Tester le menu interactif du Pere Noel | Claude | Comment simuler et verifier les options 5 et 6 du menu de `SantaClaus` ? | Controle du transfert effectif du personnage et de la sortie d'affichage attendue. | Valide les interactions utilisateur du menu. |
| Couvrir les echecs de transfert | Claude | Quels scenarios d'erreur faut-il inclure dans `SantaClausTransferMenuTest` ? | Simulation des cas de refus en s'assurant que le personnage reste dans son batiment d'origine. | Verifie la robustesse du transfert en cas d'erreur. |
| Simuler la fonte sur plusieurs tours | Claude | Comment structurer `LivingSnowmanTest` pour observer la fonte au fil des tours ? | Enchainement de plusieurs tours en comparant l'evolution en interieur et en exterieur. | Valide le mecanisme progressif de fonte. |
| Completer les tests de la fee | Claude | Peux-tu relire `ChristmasFairy` pour voir si mes assertions dans `ChristmasFairyTest` couvrent bien ses effets ? | Mise en regard des regles metier de la fee avec les cas deja testes. | Evite d'oublier un comportement secondaire de la fee. |
| Cibler les tests de l'esprit du Nord | Claude | Quelles regles specifiques de `NorthSpirit` sont les plus critiques a tester ? | Isolation des conditions particulieres d'activation et des effets attendus. | Priorise les scenarios utiles dans `NorthSpiritTest`. |
| Arreter proprement le thread en test | Claude | Comment tester `ClockTower` tout en s'assurant que le thread s'arrete bien a la fin du test ? | Ajout d'un arret explicite du thread et d'une limite de duree sur le test. | Evite de laisser un thread tourner en arriere-plan apres l'execution. |
| Valider les effets des batiments | Claude | Quelle approche utiliser dans `BuildingActivitiesTest` pour tester les activites automatiques ? | Comparaison de l'etat des personnages avant et apres le declenchement d'une activite. | Confirme l'impact reel des batiments sur les occupants. |
| Decouper les tests de fin de partie | Claude | Comment organiser `SimulationTest` pour tester clairement la victoire, la defaite et la suite du jeu ? | Separation en scenarios distincts selon chaque issue de partie. | Rend les tests de fin de partie lisibles et isoles. |
| Corriger un doublon de `getSurface()` | Claude | Pourquoi le compilateur signale-t-il un conflit sur `getSurface()` dans `Building` apres fusion ? | Suppression de la declaration en double et conservation de la signature attendue par le reste du code. | Retablit la coherence de la classe `Building`. |
| Rediger la Javadoc des classes | Claude | Peux-tu m'aider a formuler la Javadoc en francais pour mes classes et methodes principales ? | Proposition de descriptions structurees avec les balises `@param` et `@return`. | Homogeneise la documentation technique du code. |
| Documenter les classes de test | Claude | Comment commenter efficacement les tests unitaires pour expliquer l'intention de chaque scenario ? | Ajout de descriptions synthetiques sur le comportement metier verifie par chaque test. | Facilite la relecture de la suite de tests. |
| Documenter l'architecture des packages | Claude | Quel est le moyen standard en Java pour documenter le role d'un package entier ? | Creation de fichiers `package-info.java` decrivant chaque paquetage. | Clarifie le decoupage du projet dans la Javadoc. |
| Structurer le manuel utilisateur | Claude | Comment organiser le manuel utilisateur pour expliquer clairement les farces et la fonte du bonhomme de neige ? | Mise en place d'un plan clair detaillant les regles du jeu et les cas particuliers. | Rend la prise en main plus accessible aux joueurs. |
| Mettre en forme la specification | Claude | Comment presenter le document de specification pour qu'il suive fidelement le decoupage de l'enonce ? | Structuration par fonctionnalites et justification des choix de conception retenus. | Formalise l'architecture fonctionnelle du projet. |
| Generer la documentation HTML | Claude | Quelle commande lancer pour produire les pages HTML de la Javadoc du projet ? | Utilisation de l'outil `javadoc` sur les sources du projet. | Fournit une documentation navigable hors de l'IDE. |
| Actualiser le README | Claude | Peux-tu relire le README pour reperer les informations obsoletes par rapport au code actuel ? | Mise a jour des details techniques et remplacement de Travis CI par Jenkins. | Aligne la presentation du depot avec l'etat final du projet. |
