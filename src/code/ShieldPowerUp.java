package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;

public class ShieldPowerUp extends GameObject { //the structure of this power up is similar to previous power ups
    public static final int POWER_RADIUS= 10;  // radius for the power-up hitbox

    public ShieldPowerUp(Game g, Vector2D pos) {
        super(g, pos, new Vector2D(0, 0), POWER_RADIUS);
    }

    @Override
    public void update() {
        super.update();
        //check for a collision with the player's ship
        for (GameObject obj : game.objects) {
            if (obj instanceof PlayerShip && this.overlap(obj)) {
                SoundManager.play(SoundManager.powerUpSoundV1); // Play the power-up sound
                ((PlayerShip) obj).activateShield();
                game.setPowerUpMessage("Shield Activated!", 100); // Display message for 100 update cycles
                // Trigger particle effect when picked
                game.shieldPickupEffect(this.position);
                this.dead= true;
                break;
            }
        }
    }



    @Override
    public void draw(Graphics2D g) {
        int drawSize= 2 * POWER_RADIUS;
        int drawX= (int)(position.x - POWER_RADIUS);
        int drawY= (int)(position.y - POWER_RADIUS);
        g.drawImage(Constants.SHIELD_IMAGE, drawX, drawY, drawSize, drawSize, null);
    }


    @Override
    public void hit() {
        // Do nothing here so that bullets or other non-player objects don't destroy the powerup
    }


}
