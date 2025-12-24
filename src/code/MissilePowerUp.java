package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;

public class MissilePowerUp extends GameObject {
    public static final int POWER_RADIUS = 10;

    public MissilePowerUp(Game g, Vector2D pos) {
        super(g, pos, new Vector2D(0, 0), POWER_RADIUS);
    }  //creation of the power up itself

    @Override
    public void update() {
        super.update();
        for (GameObject obj : game.objects) {
            if (obj instanceof PlayerShip && this.overlap(obj)) { //if collisoin is detected between the power up and the playership
                SoundManager.play(SoundManager.powerUpSoundV1); // Play the power-up sound
                ((PlayerShip) obj).activateMissileMode(); //helper method will be triggered
                game.setPowerUpMessage("Missile Mode Activated!", 100); // Display message when power up is picked
                game.missilePickupEffect(this.position);
                this.dead = true;
                break;
            }
        }
    }


    @Override
    public void draw(Graphics2D g) {  //already explained in other power up class
        int drawSize = 3* POWER_RADIUS;
        int drawX = (int)(position.x - POWER_RADIUS);
        int drawY = (int)(position.y - POWER_RADIUS);
        g.drawImage(Constants.MISSILE_IMAGE, drawX, drawY, drawSize, drawSize, null);
    }

    @Override
    public void hit() {
        // Do nothing here so that bullets or other non-player objects don't destroy the power-up.
    }


}
