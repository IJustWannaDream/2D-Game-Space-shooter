package code;

import java.awt.*;

import java.awt.geom.AffineTransform;

import utilities.SoundManager;
import utilities.Vector2D;

public class MissileEnemy extends Saucer {
    private static final int MISSILE_COOLDOWN = 75; //so that the enemy wont spam with missiles
    private int missileTimer = MISSILE_COOLDOWN;     // counts down to 0, then fires a missile

    public MissileEnemy(Game g, Controller ctrl, Color body, Color belt) {
        super(g, ctrl, body, belt);
    }


    @Override
    public void update() {
        // get the current action from the controller then force the shoot flag to false so that only our timer fires missiles.
        Action action = ctrl.action();
        action.shoot = false;

        // Lalso let the parent update handle movement and turning.
        super.update();

        // Decrement our missile timer as previsouly hinted
        missileTimer--;

        // if the timer has expired, fire one missile and reset the timer
        if (missileTimer <= 0) {
            mkBullet(); // has been modified, now it allow the shooting of missiles
            missileTimer = MISSILE_COOLDOWN;
            System.out.println("Missile fired; timer reset to " + MISSILE_COOLDOWN);
        } else {
            System.out.println("Missile timer: " + missileTimer);
        }
    }




    @Override
    public void hit() {
        super.hit();
        SoundManager.play(SoundManager.bangMedium);  //when hit play and explosion sound
        game.explosion(this);

        // Drop either a time-slow power-up or a missile power-up upon destruction, 50% for each
        if (Math.random() < 0.5) {
            TimeSlowPowerUp timeSlow = new TimeSlowPowerUp(game, new Vector2D(position));
            game.addGameObject(timeSlow);
        } else {
            MissilePowerUp missilePU = new MissilePowerUp(game, new Vector2D(position));
            game.addGameObject(missilePU);
        }
    }

    @Override
    protected void mkBullet() {
        // Ensure the player exists
        if (game.playerShip == null) {
            return;
        }
        // Compute the direction vector from this enemy to the player
        Vector2D toPlayer = new Vector2D(game.playerShip.position).subtract(this.position);
        toPlayer.normalise();  //normailse so we only have it as unit

        // Define an offset so the missile spawns a bit away from the enemy (or else it would just self explode)
        double offsetDistance = 30; //this seems quite balanced based on my testing
        Vector2D missileStartPos = new Vector2D(position).addScaled(toPlayer, offsetDistance);

        // Create a new missile at the offset position with zero initial velocity
        Missile missile = new Missile(game, missileStartPos, new Vector2D(0, 0), false);

        // Set the missile's velocity to head toward the player, this is the homing behaviours
        missile.velocity = toPlayer.mult(Missile.MUZZLE_VELOCITY);

        SoundManager.play(SoundManager.saucerBig);

        game.addGameObject(missile);
    }


    public boolean canShootMissile() {
        return missileTimer <= 0;
    }  //this is how it knows that its okay to fire the missi

    @Override
    public void draw(Graphics2D g) {
        AffineTransform old = g.getTransform();//save the previous state then move by translating to that position
        g.translate(position.x, position.y);

        double angle = direction.angle() + Math.PI / 2;  //rotate the missisle acording to their direction+ 90 degrees to match the image's direction
        g.rotate(angle);

        int drawSize = 4 * RADIUS; // adjust as needed, then draw the image centeded to the missile
        g.drawImage(Constants.MISSILE_ENEMY, -drawSize / 2, -drawSize / 2, drawSize, drawSize, null);
        // Restore the original transform.
        g.setTransform(old);
    }





}