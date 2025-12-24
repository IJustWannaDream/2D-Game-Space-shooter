package code;

import utilities.Vector2D;
import java.awt.*;
import java.awt.geom.AffineTransform;


//This is a new type of projectile, when shot homes untill it reaches the target
public class Missile extends GameObject {
    public static final int RADIUS =3;
    public static final int MISSILE_LIFE =5; // in seconds, so that it is not broken
    public static final int MUZZLE_VELOCITY =100;
    private double lifetime;
    public boolean firedByShip;  //flag, helps to determine wether the shot came from us or from and enemy (useful for target detection)
    private GameObject target; // for homing behavior

    public Missile(Game g, Vector2D pos, Vector2D vel, boolean firedByShip) {  ///constructor
        super(g, pos, vel, RADIUS);
        this.lifetime =MISSILE_LIFE;
        this.firedByShip= firedByShip;
    }

    @Override
    public void update() {
        super.update();
        lifetime -=Constants.DT;  //decreaseses the lifetime by updates

        //condition is a check that the fire was from an enemy AND that the player ship exists
        if (!firedByShip &&game.playerShip !=null) {
            // enemies fired by the enemy ONLY target the player
            target = game.playerShip;
            Vector2D toPlayer =new Vector2D(game.playerShip.position).subtract(this.position);   //get the firection to player
            toPlayer.normalise();   //make it a unit vector
            double steeringFactor =1000; // adjust as needed, the higher the more the track will be good
            velocity.addScaled(toPlayer,steeringFactor *Constants.DT);
        }
        else if (firedByShip) {
            //for the player's missile: target the nearest valid enemy
            GameObject bestTarget= null;
            double bestDistance =Double.MAX_VALUE; // the reach is unlimited
            for (GameObject obj:game.objects) {
                // obviousyly, skip the player's ship.
                if (obj instanceof PlayerShip) continue;
                // target only enemies
                if (!(obj instanceof Saucer) && !(obj instanceof MissileEnemy) &&!(obj instanceof Asteroid))
                    continue;
                double d = this.position.dist(obj.position);
                if (d <bestDistance) {
                    bestDistance =d;
                    bestTarget = obj;  //update the target and distance when detected
                }
            }
            target = bestTarget; //set the target
            if (target != null) {
                Vector2D toTarget =new Vector2D(target.position).subtract(this.position);  //get the direction
                toTarget.normalise();  //normlize to only keep the direction
                double steeringFactor= 1000; // adjust as needed
                velocity.addScaled(toTarget, steeringFactor * Constants.DT);
            }
        }
        if (lifetime <=0) {
            dead= true;
        }
    }




    @Override
    public void draw(Graphics2D g) {
        AffineTransform originalTransform = g.getTransform(); //remember the original state
        g.translate(position.x, position.y);  //translate to missile position

        g.rotate(velocity.angle() + Math.PI / 2);  //we rotate using the missile angles so that the png actually track, plus extra 90 degrees to it matches my png

        int drawSize = 5 * RADIUS; // size of the draw
        g.drawImage(Constants.MISSILE_IMAGE, -RADIUS, -RADIUS, drawSize, drawSize, null);  //draw the picture at the center of the missile

        // Restore the original transform
        g.setTransform(originalTransform);
    }



}
