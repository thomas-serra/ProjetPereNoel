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

### Session du 08/12/2026 — Nourriture, Pere Noel et fonte du bonhomme de neige

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Modeliser les aliments | Claude | Je dois representer six aliments avec leur valeur nutritive en Java, vaut mieux faire une classe ou autre chose ? | Proposition d'une classe `Food` avec des constantes `static final` (`Food.COOKIE`, `Food.CANDY`...) et un booleen pour les friandises. | Simplifie la gestion et la comparaison des aliments. |
| Gerer les actions du Pere Noel | Claude | Tu peux verifier si ma methode `transferCharacter()` dans `SantaClaus` oublie pas un cas d'erreur ? | Verification que les deux batiments sont differents, que le personnage est bien dans celui de depart et que `welcomeCharacter()` gere la capacite. | Evite les transferts invalides entre batiments. |
| Gerer la fonte du bonhomme de neige | Claude | Comment je peux compter les tours passes a l'interieur pour le bonhomme de neige sans tout casser dans la classe mere ? | Piste d'un compteur de tours passes en interieur directement dans la classe du bonhomme de neige. | Respecte les regles de fonte demandees dans l'enonce. |
| Factoriser les tests sur les aliments | Claude | Dans `FoodTest`, je dois tester les six valeurs nutritives mais j'ai pas envie de copier-coller six fois le meme test, je fais comment ? | Exemple de verification groupee des valeurs attendues pour chaque constante d'aliment. | Evite de repeter six fois le meme bloc dans `FoodTest`. |

### Session du 09/12/2026 — Tests des personnages

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Identifier les cas limites des personnages | Claude | J'ai fini les tests de base pour mes personnages, tu vois quels cas limites il faudrait ajouter en JUnit ? | Liste des cas particuliers et situations d'erreur a verifier sur chaque classe. | Permet de mieux couvrir les cas limites dans les tests. |
| Simuler la fonte sur plusieurs tours | Claude | Comment tester la fonte dans `LivingSnowmanTest` sur plusieurs tours d'affilee ? | Idee de simuler une boucle de plusieurs tours en comparant l'etat en interieur et en exterieur. | Verifie que la fonte fonctionne bien au fil des tours. |
| Completer les tests de la fee | Claude | Tu peux relire `ChristmasFairy` et me dire si j'ai rien oublie dans `ChristmasFairyTest` ? | Comparaison entre les regles de la fee dans le code et les assertions deja ecrites. | Evite d'oublier un comportement secondaire de la fee. |
| Cibler les tests de l'esprit du Nord | Claude | Qu'est-ce qui est le plus important a tester sur `NorthSpirit` ? | Reperage des conditions d'activation propres au personnage et des effets attendus. | Aide a choisir les bons scenarios pour `NorthSpiritTest`. |

### Session du 10/12/2026 — Types scelles, thread, simulation, corrections et documentation

| Tache | Outil | Prompt (resume) | Solution proposee | Utilite |
| --- | --- | --- | --- | --- |
| Comprendre les types scelles | Claude | Comment ca marche exactement `sealed` et `permits` en Java pour bloquer l'heritage des personnages ? | Explication sur les classes `Humanoids` et `Creature` en `sealed` avec `permits`, et les sous-classes en `final`. | Permet de bien verrouiller l'heritage des personnages. |
| Gerer le thread de la tour de l'horloge | Claude | Pour la tour de l'horloge, comment la faire sonner regulierement sans bloquer le reste du jeu ? | Utilisation d'un thread daemon avec `Thread.sleep()`, arret avec `interrupt()` et `join()`, et compteur `AtomicInteger`. | Permet de faire sonner la tour en parallele du jeu. |
| Resoudre des erreurs apres un merge | Claude | J'ai plein d'erreurs de compilation depuis qu'on a merge les branches, tu peux m'aider a voir d'ou ca vient ? | Reperage des methodes en double et des signatures qui ne correspondent plus apres la fusion. | Debloque la compilation apres le merge. |
| Completer la simulation | Claude | Tu peux relire l'enonce avec moi pour voir ce qu'il manque encore dans la simulation ? | Liste des points a finir : boucle du temps, conditions de victoire/defaite, activites des batiments, rencontres funebres et farces. | Permet de verifier qu'il ne manque rien par rapport au sujet. |
| Tester le menu interactif du Pere Noel | Claude | Comment tester les choix 5 et 6 du menu du Pere Noel dans un test JUnit ? | Piste pour verifier le changement de batiment du personnage et l'affichage produit. | Valide le bon fonctionnement des options du menu. |
| Couvrir les echecs de transfert | Claude | Quels cas de refus je dois tester dans `SantaClausTransferMenuTest` ? | Liste des cas d'echec a simuler en verifiant que le personnage ne bouge pas de son batiment. | Verifie que les transferts impossibles sont bien bloques. |
| Arreter proprement le thread en test | Claude | Comment tester `ClockTower` sans laisser le thread tourner a la fin du test ? | Utilisation de `stopChiming()` et limitation du temps d'attente a 2 secondes. | Evite de bloquer les tests. |
| Valider les effets des batiments | Claude | Dans `BuildingActivitiesTest`, comment verifier que les activites automatiques des batiments marchent bien ? | Idee de comparer l'etat des personnages avant et apres le declenchement de l'activite. | Verifie l'effet reel des batiments sur les personnages. |
| Decouper les tests de fin de partie | Claude | Comment organiser `SimulationTest` pour tester la victoire, la defaite et quand la partie continue ? | Conseil de faire un test separe par scenario de fin de partie. | Rend les tests de `SimulationTest` plus clairs. |
| Corriger un doublon de `getSurface()` | Claude | Pourquoi ca me met une erreur sur `getSurface()` dans `Building` depuis le merge ? | Explication sur la presence de deux declarations de `getSurface()` et choix de la signature attendue. | Corrige le conflit dans la classe `Building`. |
| Chercher des idees pour la Javadoc | Claude | Donne-moi des exemples et des idees de formulations pour ecrire la Javadoc en francais sur mes premieres classes. | Exemples de structure et rappel des balises (`@param`, `@return`) pour rediger les premiers commentaires. | Permet de demarrer la documentation avec une base claire. |
| Generer le reste de la Javadoc | Claude | Tu peux generer la Javadoc en francais pour le reste des classes et des tests en gardant le meme style ? | Generation des commentaires Javadoc sur l'ensemble des classes et des tests, y compris ceux des coequipiers, suivie d'une relecture. | Permet d'harmoniser la documentation de tout le projet. |
| Documenter l'architecture des packages | Claude | Comment on documente un package entier en Java pour que ca apparaisse dans la Javadoc ? | Explication sur la creation de fichiers `package-info.java` pour decrire chaque paquetage. | Permet de documenter l'organisation des packages. |
| Structurer le manuel utilisateur | Claude | Donne-moi une base de ce que je dois ecrire dans le manuel utilisateur pour expliquer les farces et la fonte du bonhomme de neige. | Proposition d'un plan et de formulations pour les regles du jeu et les cas particuliers, repris ensuite dans le manuel. | Rend le manuel plus facile a suivre. |
| Mettre en forme la specification | Claude | Qu'est-ce que je dois ecrire dans le document de specification pour qu'il suive bien l'enonce ? | Proposition d'une trame reprenant les fonctionnalites du sujet et les choix de conception a detailler. | Aide a structurer le document de conception. |
| Generer la documentation HTML | Claude | C'est quoi la commande pour generer la Javadoc en HTML sur le projet ? | Rappel de l'utilisation de la commande `javadoc` sur les fichiers sources. | Permet de generer la documentation HTML du projet. |
| Actualiser le README | Claude | Dis-moi ce que je dois modifier ou ajouter dans le README pour qu'il corresponde au code final. | Reperage des parties obsoletes et propositions de mise a jour, notamment le passage de Travis CI a Jenkins. | Met a jour le README avec la version finale du projet. |
