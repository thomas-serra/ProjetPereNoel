package org.example;

import src.buildings.Chalet;
import src.buildings.ClockTower;
import src.buildings.Confectionery;
import src.buildings.Enclosure;
import src.buildings.HouseOfSantaClaus;
import src.buildings.MagicSchool;
import src.buildings.PostOffice;
import src.characters.Character;
import src.characters.creatures.Reindeer;
import src.village.Place;
import src.village.SantaClaus;
import src.village.Zone;

/**
 * Point d'entrée de l'application : crée le village de Noël et ouvre le menu du Père Noël.
 */
public class Main {

    /**
     * Lance l'application.
     *
     * @param args les arguments de la ligne de commande, non utilisés
     */
    public static void main(String[] args) {
        Zone christmasVillage = createDefaultVillage();
        SantaClaus.getInstance().openMenu(christmasVillage);
    }

    /**
     * Crée le village de départ : une zone avec deux lieux, la place centrale et le quartier nord,
     * et leurs bâtiments (bureau de poste, confiserie, tour de l'horloge, maison du Père Noël,
     * deux chalets, école de magie et enclos à rennes).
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

        centralSquare.addBuilding(postOffice);
        centralSquare.addBuilding(confectionery);
        centralSquare.addBuilding(clockTower);
        centralSquare.addBuilding(santaHouse);

        northernDistrict.addBuilding(chaletNorth);
        northernDistrict.addBuilding(chaletSouth);
        northernDistrict.addBuilding(magicSchool);
        northernDistrict.addBuilding(reindeerEnclosure);

        Zone village = new Zone("Christmas Village");
        village.addPlace(centralSquare);
        village.addPlace(northernDistrict);
        return village;
    }
}
