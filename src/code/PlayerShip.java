package code;

import utilities.SoundManager;
import utilities.Vector2D;

import java.awt.*;
import java.awt.geom.AffineTransform;

import static code.Constants.*;

public class PlayerShip extends Ship {
    public boolean shieldActive = false; //flag to detect whenever the shield is active
    public int shieldTimer = 0;
    public static final int SHIELD_DURATION = 300; // Duration in frames
    public boolean multiShotActive = false;  ///flag for the activation of multishot
    public int multiShotTimer = 0;
    public static final int MULTISHOT_DURATION = 200; // duration in frames
    public boolean scrambleActive = false;  //for the scramble effect duration
    public int scrambleTimer = 0;
    public static final int SCRAMBLE_DURATION = 200; // Duration in frams
    // Holds the current scrambled action that will persist for a few frames
    private Action currentScrambledAction = new Action();
    // How many frames to wait before generating a new scrambled action
    private int scrambleInterval = 20;
    // Timer counting down the scramble interval
    private int scrambleIntervalTimer = 0;
    public boolean missileModeActive = false;  //flag for missle mode
    public int missileModeTimer = 0;
    public static final int MISSILE_MODE_DURATION = 150;
    private FlameAnimation flameAnimation;
    private Image shipImage;  //the new ship sprite
    private double scaleFactor;


    public PlayerShip(Game g, Controller ctrl) {
        super(g, new Vector2D(FRAME_WIDTH / 2, FRAME_HEIGHT / 2), new Vector2D(0, -1), 10);
        this.ctrl = ctrl;
        shipImage = Constants.SHIP; //load the shipt from constants

        // Compute scaleFactor so the image’s largest dimension equals 2*radius
        int w = shipImage.getWidth(null);
        int h = shipImage.getHeight(null);
        int maxDim = Math.max(w, h);
        this.scaleFactor = (2.0 * radius) / maxDim;

        direction = new Vector2D(0,-1);
        thrusting = false;
        bullet = null;
        //Initialize the flame animation
        flameAnimation = new FlameAnimation();
    }

    @Override
    public void draw(Graphics2D g) {
        AffineTransform at = g.getTransform();

        // translate & rotate to the ship’s position and heading as previously done
        g.translate(position.x, position.y);
        double rot = direction.angle() + Math.PI / 2;
        g.rotate(rot);
        g.scale(DRAWING_SCALE+1.6, DRAWING_SCALE+1.6);

        // we draw the image
        int w = shipImage.getWidth(null);
        int h = shipImage.getHeight(null);  //get the height and weight
        int scaledW = (int)(w * scaleFactor);
        int scaledH = (int)(h * scaleFactor);
        // then we draw it at the center : (0,0)
        g.drawImage(shipImage, -scaledW / 2, -scaledH / 2, scaledW, scaledH, null);

        //if thrusting we draw the flame animation
        if (thrusting) {
            //save the current transform
            AffineTransform flameTx = g.getTransform();
            //scale down a bit the size of the flame
            double flameScale = 0.1;
            g.scale(flameScale, flameScale);

            // rotate the flame
            g.rotate(Math.PI);

            // Translate it to a position just behind the ship and tweaking the offset (-140 here) to bring it closer or further
            g.translate(-flameAnimation.getCurrentFrame().getWidth() / 2.0, -140);

            // finally draw the current frame of the flame animation
            g.drawImage(flameAnimation.getCurrentFrame(), 0, 0, null);

            // restore the transform for the flame
            g.setTransform(flameTx);
        }

        //draw the shield
        if (shieldActive) {
            g.setColor(new Color(0, 255, 255, 128));
            int shieldRadius = 15;
            g.drawOval(-shieldRadius, -shieldRadius, 2 * shieldRadius, 2 * shieldRadius);
        }

        //restore the original transform
        g.setTransform(at);
    }




    @Override
    public void hit() {
        if (game.devMode) {   //in dev mode, invicibility
            return;
        }
        if (shieldActive) {
            //in shield mode as well
            return;
        }
        super.hit();
        Game.loseLife();  //else lose a life if hit and play an explosion
        SoundManager.play(SoundManager.bangLarge);
        game.explosion(this);
    }


    public String toString() {
        return "Ship: " + super.toString();
    }

    public void activateShield() {
        shieldActive = true;
        shieldTimer = SHIELD_DURATION;
    }
    @Override
    public void update() {
        Action action;
        // If scrambled use a timer to update the scrambled action every few frames
        if (scrambleActive) {
            if (scrambleIntervalTimer <= 0) {
                // we generate a new scrambled action
                currentScrambledAction = new Action();
                Action original = ctrl.action();
                //randomize the directions
                if (original.thrust != 0 || original.turn != 0) {
                    int rand = Constants.RANDOM.nextInt(3); // 0,1,2 , so we have three possible option
                    if (rand == 0) { // Thrust
                        currentScrambledAction.thrust = 1;
                        currentScrambledAction.turn = 0;
                    } else if (rand == 1) { // Rotate left
                        currentScrambledAction.thrust = 0;
                        currentScrambledAction.turn = -1;
                    } else { // Rotate right
                        currentScrambledAction.thrust = 0;
                        currentScrambledAction.turn = 1;
                    }
                } else { //or just stop the ship
                    currentScrambledAction.thrust = 0;
                    currentScrambledAction.turn = 0;
                }
                // we preserve shooting input from the original action though
                currentScrambledAction.shoot = original.shoot;
                // then reset the scramble interval timer
                scrambleIntervalTimer = scrambleInterval;
            } else {
                scrambleIntervalTimer--;  //so that the scramble is limited...
            }
            action = currentScrambledAction;
        } else {
            action = ctrl.action();
        }

        // process shooting action as it remained unchanged
        if (action.shoot) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - timeLastShot > SHOT_DELAY) {
                mkBullet();
                action.shoot = false;
                timeLastShot = currentTime;
                SoundManager.fire();
            }
        }

        thrusting = (action.thrust != 0);
        if (thrusting) {
            SoundManager.play(SoundManager.thrust);  //play sound when thrusting
        }

        // we update the ship's direction and velocity based on the taken action
        direction.rotate(action.turn * STEER_RATE * Constants.DT);
        velocity = new Vector2D(direction).mult(velocity.mag());
        velocity.addScaled(direction, MAG_ACC * Constants.DT * action.thrust);
        velocity.addScaled(velocity, -DRAG);

        // call superclass update to update position
        super.update();

        // Decrement scramble timer if active
        if (scrambleActive) {
            scrambleTimer--;
            if (scrambleTimer <= 0) {
                scrambleActive = false;
            }
        }

        //Decrement missile mode timer
        if (missileModeActive) {
            missileModeTimer--;
            if (missileModeTimer <= 0) {
                missileModeActive = false;
            }
        }
        //same for multishot
        if (multiShotActive) {
            multiShotTimer--;
            if (multiShotTimer <= 0) {
                multiShotActive = false;
            }
        }
        //and shield
        if (shieldActive) {
            shieldTimer--;
            if (shieldTimer <= 0) {
                shieldActive = false;
            }
        }
        //If thrusting update the animation frames
        if (thrusting) {
            flameAnimation.update();
        }

    }



    public void activateMultiShot() {
        multiShotActive = true;
        multiShotTimer = MULTISHOT_DURATION;
    }

    @Override
    protected void mkBullet() {
        if (missileModeActive) { //when taking the power up of missile, we can fire missile
            // Create a missile
            Vector2D missilePos = new Vector2D(position);
            Vector2D missileVel = new Vector2D(velocity);
            missileVel.addScaled(direction, MUZZLE_VELOCITY); //speed of the missile is the same as the bullets one
            Missile missile = new Missile(game, missilePos, missileVel, true);
            // position the missile at the front of the ship
            missile.position.addScaled(direction, (radius + missile.radius) * 2);
            game.addGameObject(missile);
        } else if (multiShotActive) { //for the multishot power up
            // Fire the central bullet (using the default behavior)
            super.mkBullet();
            double offsetAngle = 0.2; // adjust as needed

            // Create left bullet
            Vector2D leftDirection = new Vector2D(direction).rotate(-offsetAngle);  //this is what changes
            Vector2D bulletPosLeft = new Vector2D(position);
            Vector2D bulletVelLeft = new Vector2D(velocity).addScaled(leftDirection, PlayerShip.MUZZLE_VELOCITY);
            Bullet leftBullet = new Bullet(game, bulletPosLeft, bulletVelLeft, true);
            leftBullet.position.addScaled(leftDirection, (radius + leftBullet.radius) * 2);
            game.addGameObject(leftBullet);

            // Create right bullet
            Vector2D rightDirection = new Vector2D(direction).rotate(offsetAngle);  //again this is the difference
            Vector2D bulletPosRight = new Vector2D(position);
            Vector2D bulletVelRight = new Vector2D(velocity).addScaled(rightDirection, PlayerShip.MUZZLE_VELOCITY);
            Bullet rightBullet = new Bullet(game, bulletPosRight, bulletVelRight, true);
            rightBullet.position.addScaled(rightDirection, (radius + rightBullet.radius) * 2);
            game.addGameObject(rightBullet);
        } else {
            // Regular single shot.
            super.mkBullet();
        }
    }


    public void activateScramble() {
        scrambleActive = true;
        scrambleTimer = SCRAMBLE_DURATION;
        System.out.println("Scrambled inputs activated!");  //needed some debugging...
    }

    public void activateMissileMode() {
        missileModeActive = true;
        missileModeTimer = MISSILE_MODE_DURATION;
        System.out.println("Missile mode activated!");
    }



}
