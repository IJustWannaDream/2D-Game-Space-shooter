package code;

import static code.Constants.DT;
import utilities.Vector2D;
import utilities.SoundManager;

import java.awt.*;

import static utilities.SoundManager.thrust;

public abstract class Ship extends GameObject {
    public Bullet bullet;
    protected Controller ctrl;
    public Vector2D direction;
    public boolean thrusting;
    public Color color;
 public static final int RADIUS =8;

    public static final double STEER_RATE =2 * Math.PI;

    public static final double MAG_ACC =200;

    public static final double DRAG =0.01;

    public static final double DRAWING_SCALE =1.5;

    public static final int MUZZLE_VELOCITY =100;
    protected long timeLastShot;

    public static final long SHOT_DELAY=150;

    public Ship(Game g, Vector2D position, Vector2D velocity, double radius) {
        super(g, position, velocity, radius);
    }

    protected void mkBullet() {  //this is the parent version of mkbullet method, creates a single bullet that has an initial velocity and the one of the ship
        //and decreases over time, and has a lifespan
        Vector2D bulletPos =new Vector2D(position);
        Vector2D bulletVel =new Vector2D(velocity);
        bulletVel.addScaled(direction, PlayerShip.MUZZLE_VELOCITY);
        bullet =new Bullet(game, bulletPos, bulletVel, this instanceof PlayerShip);
        bullet.position.addScaled(direction, (radius + bullet.radius) * 2);
        SoundManager.fire();
    }

    @Override
    public void update() {
        Action action =ctrl.action();  //get the players inputs
        if (action.shoot) { //if he's shooting
                long time =System.currentTimeMillis();
                if (time-timeLastShot>SHOT_DELAY) {  //check if enough time passes since thel last shot

                    mkBullet(); //create a bullet
                    action.shoot =false;
                    timeLastShot =time;
                    SoundManager.fire();  //shoting sound
                }
        }
        thrusting =action.thrust !=0;  //handle thrust , check if applied
        if (thrusting) SoundManager.play(thrust);  //playes sound if yes
        //rotate shaped based on input
        direction.rotate(action.turn * PlayerShip.STEER_RATE * DT);
        ///update velocity: maintain speed while rotating, apply thrust acceleration, apply dard to slow down the ship
        velocity =new Vector2D(direction).mult(velocity.mag());
        velocity.addScaled(direction, PlayerShip.MAG_ACC * DT * action.thrust);
        velocity.addScaled(velocity, -PlayerShip.DRAG);
        super.update();
    }

    public boolean canHit(GameObject other) {
        return (other instanceof Asteroid  || other instanceof PlayerShip);
    }

}
