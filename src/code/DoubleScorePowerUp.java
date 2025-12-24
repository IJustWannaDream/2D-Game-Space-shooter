package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;

public class DoubleScorePowerUp extends GameObject {
    public static final int POWER_RADIUS = 10;

    public DoubleScorePowerUp(Game g, Vector2D pos) {
        super(g, pos, new Vector2D(0, 0), POWER_RADIUS);  // we set the velocity to 0, as we don't want the power up to move
    }

    @Override
    public void update() {
        super.update();
        // check for collision with the player's ship.
        for (GameObject obj : game.objects) {
            if (obj instanceof PlayerShip && this.overlap(obj)) {  //if detected
                SoundManager.play(SoundManager.powerUpSoundV1); // Play the power up sound
                game.activateDoubleScore(); //look at the game class
                game.setPowerUpMessage("Double Score Activated!", 100); // Display the message for 100 update cycles
                game.doubleScorePickupEffect(this.position); //particles
                this.dead = true;  //set to ded
                break;
            }
        }
    }


    @Override
    public void draw(Graphics2D g) {
        int drawSize = 3 * POWER_RADIUS; // Adjust as needed
        int drawX = (int)(position.x - POWER_RADIUS);
        int drawY = (int)(position.y - POWER_RADIUS);
        g.drawImage(Constants.DOUBLE_SCORE, drawX, drawY, drawSize, drawSize, null);  //simply use our predifine image in constant
    }



    @Override
    public void hit() {
        // Do nothing here so that bullets or other non-player objects don't destroy the power-up, as it would be messy
    }

}
