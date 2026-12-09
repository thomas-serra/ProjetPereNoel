package src.buildings;

import src.characters.Character;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClockTower extends Building{

    public ClockTower(float surface) {
        super(surface, 0);
    }

    public void giveTime() {
        SimpleDateFormat s = new SimpleDateFormat("HH:mm:ss");
        Date date = new Date();
        System.out.println(s.format(date));
    }

    public void showTotalMagic() {
        System.out.println(Character.getTotalMagic());
    }
}
