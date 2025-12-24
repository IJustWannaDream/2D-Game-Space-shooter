package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;

public class TimeSlowPowerUp extends GameObject {  //same structure as previous power ups
    public static final int POWER_RADIUS =10;

    public TimeSlowPowerUp(Game g, Vector2D pos) {
        super(g, pos, new Vector2D(0, 0), POWER_RADIUS);
    }

    @Override
    public void update() {
        super.update();
        // check if the player's ship has collected the powerup
        for (GameObject obj : game.objects) {
            if (obj instanceof PlayerShip && this.overlap(obj)) {
                SoundManager.play(SoundManager.powerUpSoundV1); //play the sound
                // activate time slow in the game
                game.activateTimeSlow();
                //display a message on-screen.
                game.setPowerUpMessage("Time Slow Activated!", 100); // message duration: 100 frames
                // Trigger a particle
                game.timeSlowPickupEffect(this.position);
                this.dead =true;
                break;
            }
        }
    }


    @Override
    public void draw(Graphics2D g) {
        int drawSize =3 * POWER_RADIUS;
        int drawX =(int)(position.x - POWER_RADIUS);
        int drawY =(int)(position.y - POWER_RADIUS);
        g.drawImage(Constants.TIME, drawX, drawY, drawSize, drawSize, null);
    }


    @Override
    public void hit() {
        // Do nothing here so that bullets or other non-player objects don't destroy the power-up
    }

}
