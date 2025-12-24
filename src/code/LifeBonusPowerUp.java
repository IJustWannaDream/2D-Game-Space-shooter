package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;

public class LifeBonusPowerUp extends GameObject {
    public static final int POWER_RADIUS = 10;  //hitbox radius of the power up

    public LifeBonusPowerUp(Game g, Vector2D pos) {
        super(g, pos, new Vector2D(0, 0), POWER_RADIUS); //again same logic as the power ups, no movements
    }

    @Override
    public void update() {
        super.update();
        // so we wheck if it overlpas with the player
        for (GameObject obj : game.objects) {
            if (obj instanceof PlayerShip && this.overlap(obj)) {
                SoundManager.play(SoundManager.powerUpSoundV1); //play the power up sound when pocked
                Game.addLife(); //the effect is that it adds a life
                game.setPowerUpMessage("Life Bonus Acquired!", 100); // display message for 100 update frames (couple of seconds)
                game.lifeBonusPickupEffect(this.position);  // particles
                this.dead = true;
                break;
            }
        }
    }


    @Override
    public void draw(Graphics2D g) {
        int drawSize = 2 * POWER_RADIUS; // same size as the bounding circle, this size seems good after testing
        int drawX = (int)(position.x - POWER_RADIUS);
        int drawY = (int)(position.y - POWER_RADIUS);
        g.drawImage(Constants.LIFE_IMAGE, drawX, drawY, drawSize, drawSize, null);
    }


    @Override
    public void hit() {
        //we dont want any collision (bullets do not destroy the powerup, neither collisions)
    }

}
