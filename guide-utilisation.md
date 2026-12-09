# Guide d'utilisation

## Prerequis

- Java JDK 25
- Apache Maven 3.9 ou plus recent
- Git
- Une IDE compatible Java/Maven, comme IntelliJ IDEA

Le projet declare Java 25 comme version source et cible dans `pom.xml`.

Verifier les installations :

```bash
java --version
mvn --version
git --version
```

## Installation

Cloner le depot puis entrer dans le dossier du projet :

```bash
git clone https://github.com/thomas-serra/ProjetPereNoel.git
cd ProjetPereNoel
```

Maven telecharge automatiquement les dependances declares dans `pom.xml`.

## Dependances

| Outil ou dependance | Version configuree | Usage |
| --- | --- | --- |
| Java | 25 | Compilation et execution |
| Maven Compiler | Java source/cible 25 | Compilation du projet |
| JUnit Jupiter | 5.11.4 | Tests unitaires |
| JaCoCo Maven Plugin | 0.8.14 | Mesure de couverture |
| Travis CI | Ubuntu Noble | Integration continue |

Il n'y a pas de dependance externe d'execution autre que celles gerees par Maven pour les tests.

## Executer les tests

Executer toute la suite de tests :

```bash
mvn test
```

Nettoyer les fichiers generes, compiler, lancer les tests et produire les rapports :

```bash
mvn clean verify
```

Les rapports sont generes dans `target/surefire-reports/`. Le rapport HTML de couverture JaCoCo se trouve dans `target/site/jacoco/index.html`.

## Lancer l'application

La classe principale est `org.example.Main`. Elle contient actuellement un exemple d'affichage avec `Hello and welcome!`.

Dans IntelliJ IDEA :

1. Ouvrir le dossier du projet.
2. Attendre que Maven importe les dependances.
3. Ouvrir `src/main/java/org/example/Main.java`.
4. Executer la methode `main`.

Depuis Maven, compiler le projet avec :

```bash
mvn clean compile
```

## Utiliser les fonctionnalites Java

Les fonctionnalites principales sont testees dans `src/test/java/src/`. Pour cibler une classe de test, par exemple les rencontres funebres :

```bash
mvn -Dtest=FuneralMeetingTest test
```

Pour executer plusieurs classes precisement :

```bash
mvn -Dtest=CharacterTest,FuneralMeetingTest,HowlTest test
```

## Integration continue avec Travis CI

Le fichier `.travis.yml` active Java 25 et execute :

```bash
mvn clean verify
```

Pour declencher une verification :

```bash
git add .
git commit -m "fix: correction"
git push origin main
```

Travis CI doit etre active pour le depot depuis son tableau de bord GitHub. A chaque push ou pull request, il affiche un resultat vert ou rouge selon le build.
