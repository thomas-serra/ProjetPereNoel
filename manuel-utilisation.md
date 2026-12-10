# Manuel d'utilisation — Village du Père Noël

Ce manuel explique comment utiliser l'application pas à pas, à travers plusieurs scénarios.
L'installation, les tests et l'intégration continue sont décrits dans `guide-utilisation.md`.

## 1. Présentation

L'application simule le village du Père Noël. Le joueur incarne le Père Noël : depuis un menu
dans la console, il s'occupe des bâtiments et des personnages du village.

**But du jeu :** faire monter la magie de Noël totale du village jusqu'à **30**, pour que le Père Noël
lance sa tournée. Si elle tombe à **0**, la partie est perdue. Au départ, elle vaut 10.

Le village de départ est une zone, « Christmas Village », composée de deux lieux :

| Lieu | Bâtiments et personnages |
| --- | --- |
| Central Square | Post Office (Felix, elfe postier), Confectionery (Lea, enfant visiteuse ; Frosty, bonhomme de neige vivant), Clock Tower, House of Santa Claus, Reserve (nourriture) |
| Northern District | Chalet des mâles (Bernard, elfe postier), Chalet des femelles (Noelle, fée de Noël), Magic School (Jingle, lutine ; Aurora, esprit du Nord), Reindeer Enclosure (Comet et Dasher, rennes), Workshop (Pip, lutin ; Holly, fée de Noël) |

## 2. Lancer l'application

**Dans IntelliJ IDEA :**

1. Ouvrir le dossier du projet et attendre que Maven importe le projet.
2. Ouvrir `src/main/java/org/example/Main.java`.
3. Cliquer sur la flèche verte à côté de `main`, puis sur **Run 'Main.main()'**.
4. La partie s'affiche dans la console, en bas de la fenêtre. On tape les choix dans cette console, puis **Entrée**.

**Dans un terminal**, depuis la racine du projet :

```bash
mvn clean compile
java -cp target/classes org.example.Main
```

## 3. Le déroulement d'une partie

La partie se joue en **unités de temps**. Au lancement, l'application rappelle le but :

```
Goal: raise the total Christmas magic to 30 before it falls to 0.

=== Time interval 1 ===
Total Christmas magic: 13/30
```

À chaque unité de temps :

1. **Le temps passe tout seul :**
   - chaque personnage fait les activités de son bâtiment (voir le tableau ci-dessous), ce qui fait monter sa magie ;
   - au hasard, des personnages ont plus faim, sont plus fatigués, perdent de la magie ou émettent un son ;
   - au hasard, des bâtiments se salissent ; les occupants d'un bâtiment sale (`BAD`) perdent de la magie ;
   - les réserves se remplissent parfois de nourriture ;
   - parfois, dans un bâtiment où se trouvent une créature et un humanoïde, un humanoïde se fait **dévorer**
     (de préférence s'il dort) : il disparaît, et les humanoïdes qui assistent à la rencontre funèbre perdent 5 de magie ;
   - parfois, un lutin devient farceur le temps de jouer une farce dans son bâtiment : la magie des humanoïdes
     qui ne travaillent pas monte un peu, celle des créatures baisse un peu ;
   - un bonhomme de neige vivant qui reste plus de 3 unités de temps de suite à l'intérieur fond et disparaît.
     Seule l'aire de jeux est en plein air : il n'y fond jamais.
2. La magie totale s'affiche : `Total Christmas magic: 13/30`.
3. **Le Père Noël agit** depuis son menu, avec **5 actions** au plus.
4. Une nouvelle unité de temps commence.

La partie s'arrête quand la magie atteint 30 (victoire), quand elle tombe à 0 (défaite),
ou quand le joueur quitte avec le choix `0`.

**Activités automatiques dans les bâtiments :**

| Bâtiment | Activité des personnages présents |
| --- | --- |
| Tous | Les enfants visiteurs se divertissent partout (leur magie compte double) |
| Workshop | Les lutins et les fées de Noël travaillent |
| Post Office | Les elfes postiers travaillent |
| Magic School | Les êtres fantastiques se comportent en êtres fantastiques |
| Playground | Les personnages se divertissent et se comportent en êtres fantastiques |
| Shop | Les personnages se divertissent |
| Confectionery | Les personnages mangent un biscuit |
| Chalet | Les humanoïdes se reposent (ils récupèrent de la fatigue) |
| Enclosure | Les créatures se reposent |

## 4. Comprendre l'écran

### 4.1 Le menu

```
=== Santa Claus Menu ===
1. Display building characteristics (sorted by name, cleanliness, durability)
2. Inspect a building
3. Maintain a building (cleanliness)
4. Repair a building (durability)
5. Transfer a character
6. Display the characters of the village
0. Exit
Choice:
```

| Choix | Action | Compte comme une action ? |
| --- | --- | --- |
| 1 | Afficher tous les bâtiments, du plus sale au plus propre pour un même nom | Non |
| 2 | Inspecter un bâtiment : ses caractéristiques et ses personnages | Oui |
| 3 | Entretenir un bâtiment **sale et vide** : sa propreté monte de 30 (100 au plus) | Oui |
| 4 | Réparer un bâtiment : sa durabilité monte de 30 (100 au plus) | Oui |
| 5 | Transférer un personnage d'un bâtiment à un autre | Oui |
| 6 | Afficher le nombre de personnages du village et les personnages de chaque bâtiment | Non |
| 0 | Quitter la partie | — |

Après la 5e action, l'application affiche `Action limit reached for this time interval.`
et passe à l'unité de temps suivante.

### 4.2 Lire une ligne de bâtiment

```
7. Post Office | surface=120.0 | capacity=1/10 | cleanliness=45.0 (CORRECT) | durability=80.0 | closed=false
```

| Élément | Signification |
| --- | --- |
| `7.` | Numéro à taper pour choisir ce bâtiment |
| `surface` | Superficie du bâtiment, en m² |
| `capacity=1/10` | Nombre de personnages présents / nombre maximal |
| `cleanliness` | Propreté, de 0 à 100 : `BAD` jusqu'à 33, `CORRECT` jusqu'à 66, `GOOD` au-dessus |
| `durability` | Durabilité, de 0 à 100 |
| `closed` | `true` si le bâtiment est fermé et refuse les nouveaux arrivants |

## 5. Scénarios d'utilisation

Dans les scénarios, ce qu'il faut taper est indiqué après **Taper**, et ce que l'application
répond est montré dans les blocs de texte. Le temps qui passe est tiré au hasard : les valeurs
de propreté et de magie peuvent être un peu différentes chez vous.

### Scénario 1 — Consulter l'état du village

But : voir quels bâtiments ont besoin du Père Noël.

1. Lancer l'application.
2. **Taper** `1`.

```
=== Buildings (sorted by name, cleanliness, durability) ===
1. Chalet | surface=85.0 | capacity=1/6 | cleanliness=17.0 (BAD) | durability=40.0 | closed=false
2. Chalet | surface=90.0 | capacity=1/6 | cleanliness=25.0 (BAD) | durability=70.0 | closed=false
3. Clock Tower | surface=60.0 | capacity=0/0 | cleanliness=90.0 (GOOD) | durability=50.0 | closed=false
4. Confectionery | surface=110.0 | capacity=2/8 | cleanliness=85.0 (GOOD) | durability=95.0 | closed=false
5. House of Santa Claus | surface=200.0 | capacity=0/0 | cleanliness=100.0 (GOOD) | durability=100.0 | closed=false
6. Magic School | surface=150.0 | capacity=2/12 | cleanliness=60.0 (CORRECT) | durability=55.0 | closed=false
7. Post Office | surface=120.0 | capacity=1/10 | cleanliness=45.0 (CORRECT) | durability=80.0 | closed=false
8. Reindeer Enclosure | surface=250.0 | capacity=2/8 | cleanliness=30.0 (BAD) | durability=65.0 | closed=false
9. Reserve | surface=80.0 | capacity=0/100 | cleanliness=100.0 (GOOD) | durability=90.0 | closed=false
10. Workshop | surface=120.0 | capacity=2/6 | cleanliness=70.0 (GOOD) | durability=75.0 | closed=false
```

3. Lire la liste : les deux chalets et l'enclos des rennes sont sales (`BAD`). Leurs occupants
   perdent de la magie à chaque unité de temps.
   Pour un même nom, le bâtiment le plus sale, puis le moins solide, passe en premier.

### Scénario 2 — Voir les personnages du village

1. **Taper** `6`.

```
=== Characters of the village: 11 ===
Chalet:
ChristmasFairy{name='Noelle', sex=FEMALE, age=180, ..., magicIndicator=-1, ...}
Chalet:
PostmasterElf{name='Bernard', sex=MALE, age=520, ..., magicIndicator=-1, ...}
Confectionery:
VisitingChild{name='Lea', sex=FEMALE, age=7, ..., magicIndicator=2, ...}
...
```

2. Chaque bâtiment occupé est suivi de ses personnages, avec leur faim (`hungerLevel`),
   leur fatigue (`tiredLevel`) et leur magie (`magicIndicator`). Noelle et Bernard ont déjà perdu de la magie :
   leurs chalets sont sales. Cet affichage ne compte pas comme une action.

### Scénario 3 — Inspecter un bâtiment

1. **Taper** `2`. La liste triée des bâtiments s'affiche, suivie de `Select building number (1-10):`.
2. **Taper** `7` pour le bureau de poste.

```
Post Office | surface=120.0 | capacity=1/10 | cleanliness=45.0 (CORRECT) | durability=80.0 | closed=false
PostmasterElf{name='Felix', sex=MALE, age=480, ..., magicIndicator=1, ...}
```

3. Felix travaille au bureau de poste : sa magie monte à chaque unité de temps. L'inspection compte comme une action.

### Scénario 4 — Transférer un personnage

But : sortir Noelle de son chalet sale pour la mettre au travail.

1. **Taper** `5`. La liste triée s'affiche : **taper** `1` pour le premier chalet.
2. Les personnages du chalet s'affichent :

```
1. Noelle
Select character number (1-1):
```

3. **Taper** `1` pour Noelle. La liste des bâtiments s'affiche de nouveau : **taper** `7` pour le bureau de poste.

```
Noelle has been transferred.
```

4. Noelle est maintenant au bureau de poste : elle ne perd plus de magie à cause du chalet sale.

Messages possibles :

| Message | Cause |
| --- | --- |
| `No characters inside.` | Le bâtiment de départ est vide |
| `Invalid character number.` | Le numéro de personnage n'existe pas |
| `This character cannot be transferred` | Le bâtiment d'arrivée est le même, ou il refuse le personnage (bâtiment plein ou fermé, chalet de l'autre sexe, créature au bureau de poste ou à l'atelier…) |

### Scénario 5 — Entretenir un bâtiment sale

Un bâtiment ne peut être entretenu que s'il est **sale et vide**.

1. Après le scénario 4, le premier chalet est vide. **Taper** `3`, puis `1`.

```
Building maintained: Chalet | surface=85.0 | capacity=0/6 | cleanliness=47.0 (CORRECT) | durability=40.0 | closed=false
```

2. La propreté est passée de 17 à 47 : le chalet n'est plus sale.

**Cas refusés** (la tentative compte quand même comme une action) :

| On entretient… | L'application répond |
| --- | --- |
| un bâtiment occupé, par exemple le deuxième chalet | `The building must be empty to be maintained` |
| un bâtiment déjà propre (`GOOD`) | `The building is already clean, it cannot be maintained` |
| la réserve | `The reserve requires no maintenance` |

### Scénario 6 — Réparer un bâtiment

1. **Taper** `4`, puis `3` pour la tour de l'horloge, dont la durabilité est à 50.

```
Building repaired: Clock Tower | surface=60.0 | capacity=0/0 | cleanliness=90.0 (GOOD) | durability=80.0 | closed=false
```

2. **Cas refusé :** réparer la maison du Père Noël (**taper** `4` puis `5`), déjà à 100, affiche
   `The building is already at maximum durability, it cannot be repaired`.

### Scénario 7 — Se tromper dans une saisie

| On tape | L'application répond |
| --- | --- |
| `9` dans le menu | `Invalid choice. Please enter a number between 0 and 6.` |
| `2` puis `x` | `Please enter a valid number.` |
| `2` puis `99` | `Invalid building number.` |

Après chaque erreur, le menu revient : rien n'est modifié dans le village.

### Scénario 8 — Passer à l'unité de temps suivante

1. Faire 5 actions (inspecter, entretenir, réparer ou transférer).
2. L'application affiche :

```
Action limit reached for this time interval.

=== Time interval 2 ===
Total Christmas magic: 14/30
```

3. Le temps a passé : les personnages ont fait leurs activités, et le menu revient avec 5 nouvelles actions.

### Scénario 9 — Gagner une partie

Quelques conseils pour faire monter la magie :

- sortir les personnages des bâtiments sales, puis entretenir ces bâtiments une fois vides ;
- mettre les humanoïdes là où ils ont une activité propre : lutins et fées de Noël à l'atelier,
  elfes postiers au bureau de poste ; un enfant visiteur gagne de la magie partout ;
- séparer les humanoïdes des créatures, pour éviter qu'ils se fassent dévorer.

Par exemple, dès la première unité de temps, transférer Bernard et Noelle de leurs chalets vers le bureau de poste
et l'atelier, et Lea de la confiserie (où elle est avec Frosty) vers l'atelier. Quand la magie atteint 30 :

```
Total Christmas magic: 31/30
The Christmas magic is strong enough: Santa Claus starts his tour. You win!
```

### Scénario 10 — Perdre une partie

Si le Père Noël ne fait rien, les bâtiments se salissent et des humanoïdes se font dévorer :
la magie finit par tomber à 0.

```
Total Christmas magic: 0/30
There is no Christmas magic left in the village. You lose!
```

### Scénario 11 — Quitter

1. Dans le menu, **taper** `0`.

```
Exiting Santa Claus menu.
Santa Claus leaves the village. See you soon!
```

2. L'application s'arrête.

## 6. Les autres fonctionnalités

Certaines fonctionnalités du village (loups-garous, meutes, hurlements…) ne se voient pas dans la partie, car le village de départ n'a pas de loup-garou.
Elles se voient en lançant leurs tests, depuis la racine du projet. Par exemple :

```bash
mvn -Dtest=PixiePrankTest test
```

| Fonctionnalité | Ce qu'on peut voir | Tests à lancer |
| --- | --- | --- |
| Simulation | Activités automatiques, rencontres funèbres, victoire, défaite, bâtiments uniques | `SimulationTest` |
| Personnages | Faim, fatigue, déplacements, repas, magie de Noël totale et partie perdue à 0 | `CharacterTest`, `FoodTest` |
| Sortes de personnages | Seules les sortes de personnages du village peuvent être des humanoïdes ou des créatures | `SealedCharacterTest` |
| Humanoïdes | Lutins, fées de Noël, elfes postiers et enfants visiteurs (magie double) | `PixieTest`, `ChristmasFairyTest`, `PostmasterElfTest`, `VisitingChildTest` |
| Créatures | Rennes, esprits du Nord, bonhomme de neige qui fond après 3 tours à l'intérieur | `ReindeerTest`, `NorthSpiritTest`, `LivingSnowmanTest` |
| Farces | Un lutin farceur joue une farce ; la magie des humanoïdes qui ne travaillent pas monte, celle des créatures baisse | `PixiePrankTest` |
| Événements des bâtiments | Les personnages présents sont prévenus des événements de leur bâtiment | `BuildingEventObserverTest` |
| Tour de l'horloge | La tour sonne à intervalle régulier et donne l'heure et la magie totale | `ClockTowerTest` |
| Village | Zones, lieux, limites de 1000 m² et de 50 personnages, saison des amours | `PlaceTest`, `MatingSeasonAndVillageTest` |
| Loups-garous | Meutes, couple alpha, rangs, domination, transformation en humain, solitaires | `AlphaCoupleTest`, `WerewolfDominationSubmissionTest`, `WerewolfTransformationTest`, `SolitaryWerewolfTest` |
| Hurlements et colonies | Hurlements entendus partout, réponses des meutes, colonies par zone | `HowlTest`, `WerewolfHowlTest`, `ColonyTest` |
| Menu du Père Noël | Tri des bâtiments, inspection, entretien, réparation, transfert | `SantaClausBuildingSortAndMenuTest`, `SantaClausTransferMenuTest` |

Pour lancer tous les tests d'un coup : `mvn test`. Le détail de chaque test est expliqué dans la Javadoc.
