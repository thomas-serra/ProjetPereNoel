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
| Jenkins + Docker | Jenkins LTS / Docker Compose | Integration continue locale ou serveur |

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

La classe principale est `org.example.Main`.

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

## Integration continue avec Jenkins et Docker

Le projet fournit une configuration Jenkins prete a l'emploi via Docker :

- `Jenkinsfile` : pipeline declaratif qui verifie Java/Maven, execute `mvn -B clean verify`, publie les resultats JUnit et archive le rapport JaCoCo et le `.jar`.
- `docker-compose.yml` : lance le conteneur Jenkins avec le volume persistant `jenkins_home` et monte le depot courant dans `/workspace-local`.
- `docker/jenkins/Dockerfile` : installe Eclipse Temurin JDK 25 (`x64`/`aarch64`), Apache Maven `3.9.11` et les plugins Jenkins.
- `docker/jenkins/plugins.txt` : liste des plugins preinstalles (`configuration-as-code`, `job-dsl`, `workflow-aggregator`, `git`, `junit`).
- `docker/jenkins/jenkins.yaml` : configure automatiquement Jenkins (JCasC), le compte administrateur, les variables `JAVA_HOME`/`MAVEN_HOME` et deux pipelines preconfigures :
  - `ProjetPereNoel-Local` : compile et teste la branche/commit `HEAD` du depot local.
  - `ProjetPereNoel-GitHub` : compile et teste la branche `main` depuis GitHub.

### Prerequis Docker

- **Docker** et **Docker Compose** (`docker compose version`).
- Sous Windows avec WSL : installer **Docker Desktop** et activer l'integration WSL 2 dans *Settings > Resources > WSL Integration*.

### Demarrer Jenkins

Depuis la racine du projet :

```bash
docker compose up -d --build
```

Suivre les logs jusqu'a voir `Jenkins is fully up and running` :

```bash
docker compose logs -f jenkins
```

### Se connecter et lancer un build

1. Ouvrir [http://localhost:8080](http://localhost:8080) dans le navigateur.
2. Se connecter avec les identifiants par defaut :
   - Utilisateur : `admin` (modifiable via `JENKINS_ADMIN_USER`)
   - Mot de passe : `admin` (modifiable via `JENKINS_ADMIN_PASSWORD`)
3. Choisir le job `ProjetPereNoel-Local` (pour tester vos commits locaux) ou `ProjetPereNoel-GitHub` (pour tester `main` sur GitHub).
4. Cliquer sur **Lancer un build** (*Build Now*).
5. Consulter ensuite l'onglet **Test Result** (rapports JUnit) et les **Build Artifacts** (rapport JaCoCo dans `target/site/jacoco/` et `.jar`).

> **Important :** `ProjetPereNoel-Local` lit les commits Git locaux. Pensez a faire `git add` puis `git commit` avant de lancer un build local dans Jenkins.

### Arreter ou reinitialiser Jenkins

Arreter le conteneur (en conservant l'historique des builds) :

```bash
docker compose down
```

Arreter et supprimer completement le volume Jenkins (pour repartir a zero apres une modification de `jenkins.yaml`) :

```bash
docker compose down -v
docker compose up -d --build
```

