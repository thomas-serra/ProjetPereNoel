package org.example;

import src.buildings.Chalet;
import src.buildings.ClockTower;
import src.buildings.Confectionery;
import src.buildings.Enclosure;
import src.buildings.HouseOfSantaClaus;
import src.buildings.MagicSchool;
import src.buildings.PostOffice;
import src.buildings.Reserve;
import src.buildings.Workshop;
import src.characters.Character;
import src.characters.creatures.LivingSnowman;
import src.characters.creatures.NorthSpirit;
import src.characters.creatures.Reindeer;
import src.characters.humanoids.ChristmasFairy;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.PostmasterElf;
import src.characters.humanoids.VisitingChild;
import src.modules.Food;
import src.village.Place;
import src.village.Zone;

import java.util.List;

/**
 * Point d'entrée de l'application : crée le village de Noël et lance une partie.
 */
public class Main {

    /**
     * Lance une partie complète dans la console.
     *
     * @param args les arguments de la ligne de commande, non utilisés
     */
    public static void main(String[] args) {
        Zone christmasVillage = createDefaultVillage();
        christmasVillage.play();
    }

    /**
     * Crée le village de départ : une zone avec deux lieux, la place centrale et le quartier nord.
     * La place centrale contient le bureau de poste, la confiserie, la tour de l'horloge, la maison du Père Noël
     * et une réserve de nourriture ; le quartier nord contient deux chalets, l'école de magie, l'enclos à rennes
     * et l'atelier. Onze personnages sont déjà installés dans les bâtiments.
     *
     * @return la zone du village
     */
    public static Zone createDefaultVillage() {
        Place centralSquare = new Place("Central Square", 5);
        Place northernDistrict = new Place("Northern District", 5);

        PostOffice postOffice = new PostOffice(120f, 10);
        postOffice.setName("Post Office");
        postOffice.setCleanlinessDegree(45.0);
        postOffice.setDurability(80.0);

        Chalet chaletNorth = new Chalet(90f, 6, Character.Sex.MALE);
        chaletNorth.setName("Chalet");
        chaletNorth.setCleanlinessDegree(25.0);
        chaletNorth.setDurability(70.0);

        Chalet chaletSouth = new Chalet(85f, 6, Character.Sex.FEMALE);
        chaletSouth.setName("Chalet");
        chaletSouth.setCleanlinessDegree(25.0);
        chaletSouth.setDurability(40.0);

        Confectionery confectionery = new Confectionery(110f, 8);
        confectionery.setName("Confectionery");
        confectionery.setCleanlinessDegree(85.0);
        confectionery.setDurability(95.0);

        MagicSchool magicSchool = new MagicSchool(150f, 12);
        magicSchool.setName("Magic School");
        magicSchool.setCleanlinessDegree(60.0);
        magicSchool.setDurability(55.0);

        Enclosure<Reindeer> reindeerEnclosure = new Enclosure<>(250f, 8, false, Reindeer.class);
        reindeerEnclosure.setName("Reindeer Enclosure");
        reindeerEnclosure.setCleanlinessDegree(30.0);
        reindeerEnclosure.setDurability(65.0);

        ClockTower clockTower = new ClockTower(60f);
        clockTower.setName("Clock Tower");
        clockTower.setCleanlinessDegree(90.0);
        clockTower.setDurability(50.0);

        HouseOfSantaClaus santaHouse = new HouseOfSantaClaus(200f);
        santaHouse.setName("House of Santa Claus");
        santaHouse.setCleanlinessDegree(100.0);
        santaHouse.setDurability(100.0);

        Reserve reserve = new Reserve(80f, 100, List.of(Food.COOKIE, Food.HOT_CHOCOLATE, Food.CANDY_CANE), 10);
        reserve.setName("Reserve");
        reserve.setDurability(90.0);

        Workshop workshop = new Workshop(120f, 6);
        workshop.setName("Workshop");
        workshop.setCleanlinessDegree(70.0);
        workshop.setDurability(75.0);

        centralSquare.addBuilding(postOffice);
        centralSquare.addBuilding(confectionery);
        centralSquare.addBuilding(clockTower);
        centralSquare.addBuilding(santaHouse);
        centralSquare.addBuilding(reserve);

        northernDistrict.addBuilding(chaletNorth);
        northernDistrict.addBuilding(chaletSouth);
        northernDistrict.addBuilding(magicSchool);
        northernDistrict.addBuilding(reindeerEnclosure);
        northernDistrict.addBuilding(workshop);

        workshop.welcomeCharacter(new Pixie("Pip", Character.Sex.MALE, 312));
        workshop.welcomeCharacter(new ChristmasFairy("Holly", Character.Sex.FEMALE, 150));
        postOffice.welcomeCharacter(new PostmasterElf("Felix", Character.Sex.MALE, 480));
        magicSchool.welcomeCharacter(new Pixie("Jingle", Character.Sex.FEMALE, 205));
        magicSchool.welcomeCharacter(new NorthSpirit("Aurora", Character.Sex.FEMALE, 1000));
        confectionery.welcomeCharacter(new VisitingChild("Lea", Character.Sex.FEMALE, 7));
        confectionery.welcomeCharacter(new LivingSnowman("Frosty", Character.Sex.MALE, 1));
        reindeerEnclosure.welcomeCharacter(new Reindeer("Comet", Character.Sex.FEMALE, 8));
        reindeerEnclosure.welcomeCharacter(new Reindeer("Dasher", Character.Sex.MALE, 9));
        chaletNorth.welcomeCharacter(new PostmasterElf("Bernard", Character.Sex.MALE, 520));
        chaletSouth.welcomeCharacter(new ChristmasFairy("Noelle", Character.Sex.FEMALE, 180));

        Zone village = new Zone("Christmas Village");
        village.addPlace(centralSquare);
        village.addPlace(northernDistrict);
        return village;
    }
}
