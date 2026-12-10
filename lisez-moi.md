# Projet Pere Noel

Projet Java simulant un village du Pere Noel avec ses personnages, ses batiments, ses creatures, ses objets magiques et ses evenements.

Le programme gere notamment :

- les humanoides, les lutins et les creatures fantastiques ;
- les huttes, bureaux de poste, reserves et autres batiments ;
- les hurlements des lycanthropes, les meutes, les colonies et les transformations ;
- les saisons d'accouplement, les jouets, les sorts et les pranks ;
- les rencontres funebres, les temoins, la faim des creatures et la magie de Noel ;
- l'observation des evenements et des personnages par les batiments.

Le projet est construit avec Maven. Les tests JUnit 5 sont executes lors de la verification Maven et le rapport de couverture JaCoCo est genere. Les changements pousses sur le depot peuvent etre verifies automatiquement par Jenkins (voir guide-utilisation.md).

## Documentation

- [guide-utilisation.md](guide-utilisation.md) : installation, dependances, commandes et utilisation de l'application.
- [manuel-utilisation.md](manuel-utilisation.md) : manuel d'utilisation, avec des scenarios pas a pas.
- [prompts.md](prompts.md) : synthese des demandes faites aux assistants Copilot, Antigravity et Claude pendant le developpement.

## Structure principale

```text
src/main/java/       Code source de l'application
src/test/java/       Tests JUnit
pom.xml              Configuration Maven et dependances
Jenkinsfile          Pipeline d'integration continue Jenkins
docker/              Configuration Docker de Jenkins
target/              Fichiers generes par Maven
```

## Demarrage rapide

```bash
java --version
mvn --version
mvn clean verify
```
