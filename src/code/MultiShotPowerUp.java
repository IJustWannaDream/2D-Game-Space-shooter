package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;

public class MultiShotPowerUp extends GameObject {
    public static final int POWER_RADIUS = 10;  // the hitbox radius for the power-up

    public MultiShotPowerUp(Game g, Vector2D pos) {
        super(g, pos, new Vector2D(0, 0), POWER_RADIUS);
    }

    @Override
    public void update() {
        super.update();
        // check collision with the player's ship.
        for (GameObject obj : game.objects) {
            if (obj instanceof PlayerShip && this.overlap(obj)) {
                SoundManager.play(SoundManager.powerUpSoundV1); // play the power up sound
                ((PlayerShip) obj).activateMultiShot();
                game.setPowerUpMessage("Multi Shot Acquired!", 100);
                // trigger a particle burst effect at the power-up's location.
                game.multiShotPickupEffect(this.position);
                this.dead = true;
                break;
            }
        }
    }


    @Override
    public void draw(Graphics2D g) {
        int drawSize = 3 * POWER_RADIUS; // or adjust as needed
        int drawX = (int)(position.x - POWER_RADIUS);
        int drawY = (int)(position.y - POWER_RADIUS);
        g.drawImage(Constants.MULTISHOT_IMAGE, drawX, drawY, drawSize, drawSize, null);
    }


    @Override
    public boolean canCollide(GameObject other) {
        // Only allow collision with the player's ship.
        return (other instanceof PlayerShip);
    }

    @Override
    public void hit() {
    }

    @Override
    public void collisionHandling(GameObject other) {
        // only process collision if it's with the player's ship
        if (other instanceof PlayerShip && this.overlap(other)) {
            SoundManager.play(SoundManager.powerUpSoundV1); // Play the power up sound
            ((PlayerShip) other).activateMultiShot();
            game.multiShotPickupEffect(this.position);
            this.dead = true;
        }
    }



}
