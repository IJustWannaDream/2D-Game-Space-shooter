package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;

public class ScrambleInputDebuff extends GameObject {  // the structure and methods of this one is quite similar to other power up classes
    public static final int POWER_RADIUS= 10; // Debuff hitbox size

    public ScrambleInputDebuff(Game g, Vector2D pos) {
        super(g, pos, new Vector2D(0, 0), POWER_RADIUS);
    }

    @Override
    public void update() {
        super.update();
        // Check if the player's ship has collided with the debuff
        for (GameObject obj : game.objects) {
            if (obj instanceof PlayerShip && this.overlap(obj)) {
                SoundManager.play(SoundManager.powerUpSoundV1); // Play the power-up sound
                ((PlayerShip) obj).activateScramble();
                game.setPowerUpMessage("Scramble Activated!", 100); // Display message for 100 frames
                game.scramblePickupEffect(this.position);
                this.dead= true;
                break;
            }
        }
    }


    @Override
    public void draw(Graphics2D g) {
        int drawSize= 3 * POWER_RADIUS; // Adjust as needed
        int drawX= (int)(position.x - POWER_RADIUS);
        int drawY= (int)(position.y - POWER_RADIUS);
        g.drawImage(Constants.SCRAMBLE, drawX, drawY, drawSize, drawSize, null);
    }


    @Override
    public void hit() {
        // Do nothing here so that bullets or other non-player objects don't destroy the power-up.
    }


}
