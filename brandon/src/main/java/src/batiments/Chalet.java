package src.batiments;
import src.personnages.humanoides.Humanoides;

import java.util.Iterator;
import java.util.List;

public class Chalet extends Batiment{

    Personnage.Sexe accueilleSexe

    public Chalet(float superficie, int capaciteAccueil, Personnage.Sexe sexe) {
        super(superficie, capaciteAccueil);
        this.accueilleSexe = sexe;
    }


    public void accueillirPersonnage(TypeHumanoide p) {
        if (p instanceof Humanoides && p.getSexe() == this.accueilleSexe) super.accueillirPersonnage(p);
        else throw new IllegalArgumentException("Ce Personnage essaie d'acceder a un dortoir qui lui est interdit");
    }

    public void reposHumanoide(TypeHumanoide p) {
        List<?> lst = super.getLstPersonnages();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(p)) p.activite(false);
        }
    }



}
