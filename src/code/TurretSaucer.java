package code;

import java.awt.*;

import utilities.SoundManager;
import utilities.Vector2D;
public class TurretSaucer extends Saucer {
    public TurretSaucer(Game g, Controller ctrl, Color body, Color belt) {
        super(g, ctrl, body, belt);
        // this ensure the turret remains stationary
        velocity.set(0, 0);
    }

    @Override
    public void update() {

        Action action =ctrl.action();
        direction.rotate(action.turn * PlayerShip.STEER_RATE * Constants.DT);  //the only thing we update is the rotation
        // although it remains static: no change to position or velocity
        if (action.shoot) {
            mkBullet();
        }
    }

    @Override
    public void hit() {
        // Mark turret as dead
        this.dead =true;
        SoundManager.play(SoundManager.bangMedium);  //play explosion sound
        game.explosion(this);

        // With 30% chance drop only a scramble debuff.
        if (Math.random() < 0.30) {
            ScrambleInputDebuff debuff =new ScrambleInputDebuff(game, new Vector2D(position));
            game.addGameObject(debuff);
        }
    }
    @Override
    public boolean canCollide(GameObject other) {
        if (other instanceof Asteroid) {
            return false;
        }
        return super.canCollide(other);
    }

    @Override
    public void draw(Graphics2D g) {
        int drawSize =45;
        // we center the image on the turret's position:
        int drawX =(int)(position.x - drawSize / 2);
        int drawY =(int)(position.y - drawSize / 2);
        g.drawImage(Constants.TURRET, drawX, drawY, drawSize, drawSize, null); //draw the turrets image
    }



}