package code;

import static code.Constants.DT;

public class AimNShoot implements Controller {
    public static final double SHOOTING_DISTANCE = Bullet.BULLET_LIFE * Ship.MUZZLE_VELOCITY;    //represents the shooting distance, how long the bullet is alive* the velocity of the shp (d=v*t)

    public static final double SHOOTING_ANGLE = 0.6 * Ship.STEER_RATE * DT;  //Constant for the angle, depends on how is the ship possition (but also DT for smoth updates)
    public Game game; //Game instance

    private Ship ship; //chip instance
    private Action action = new Action();  //action object to store the inputs


    public AimNShoot(Game game) {
        this.game = game;
    }  //constructor simply sets the game instance

    public void setShip(Ship ship) {
        this.ship = ship;
    }  //method to assign the ship to manage

    @Override
    public Action action() {
        if (game.playerShip == null) {  //so if there is no player ship, all the variables are turned to OFF (0/false)
            action.turn = 0;
            action.thrust = 0;
            action.shoot = false;
            return action;
        }
        //So we always want the enemies ship to ALWAYS aim at the players's ship

        GameObject target = game.playerShip;
        double distance = ship.position.dist(target.position); //this represents the distance that seperate the enmy from the player's ship

        action.turn = Controllers.aim(ship, target); //this is used to calculate the angle needed to reach the target


        //So I updated the AI's behaviour
        //When a ship is too far, it thrusts to close up the distance, if too close, will back off a bit to not collide with the ship and explode
        //I added the below variable to control how close can the enemy be from the player's ship
        double desiredDistance = 100; //this works  with pixel, 100 seems like a good option post testing

        // As explained above:If the saucer is too close, back up (thrust negative), otherwise move forward.
        if (distance < desiredDistance) {
            action.thrust = -1;
        } else {
            action.thrust = 1;
        }

        // Shooting logic remains the same, but depends on either its a Saucer or a Missile enemy
        if (ship instanceof MissileEnemy) {
            MissileEnemy me = (MissileEnemy) ship;
            action.shoot = me.canShootMissile();  //missiles track the players ship, so no need to calculate an angle
        } else {
            if (Math.abs(action.turn) < 0.1) {  //for saucers, if the angle is near 0, the decision of shooting will maed based on distance
                action.shoot = (distance < SHOOTING_DISTANCE + target.radius); //true when this conditoinal statement is triggered
            } else {
                action.shoot = false;  //false otherwide
            }
        }

        return action;
    }





}
