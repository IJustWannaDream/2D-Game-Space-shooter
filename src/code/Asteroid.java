package code;

import utilities.SoundManager;
import utilities.Vector2D;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;

import static code.Constants.FRAME_HEIGHT;
import static code.Constants.FRAME_WIDTH;

import java.util.List;

public class Asteroid extends GameObject {
    //public Sprite sprite;
    public double rotationPerFrame;  //To ensure smooth turning
    private double scaleFactor;  //scale factor is made so that the sprite matches the bounding circle
    public Vector2D direction;  //the direction it is facing

    public Polygon polygon; //used for collision detection

    //ow the size and speed:
    public static final double MAX_SPEED = 100;
    public static final int MIN_POINTS = 20, MAX_POINTS = 40;
    public static final int MIN_RADIUS = 10, MAX_RADIUS = 20;
     public boolean isLarge = true;  //tells wether the asteroid has been splitted or not
    public List<Asteroid> spawnedAsteroids = new ArrayList<Asteroid>();  //keep track of the spawned asteroids
    private Image sprite;




    public Asteroid(Game g, Vector2D pos, double vx, double vy, boolean isLarge) {
        //The previous version of the constructor has been kept for procedural levels generations
        //We call it for the position velocity and temp radius
        super(g, pos, new Vector2D(vx, vy), 0);
        this.isLarge = isLarge;

        if (Math.random() < 0.5) {      //I have two sprietes, randomly choose between the two of them
            sprite = Constants.ASTEROID1;
        } else {
            sprite = Constants.ASTEROID2;
        }
        double dir = Math.random() * 2 * Math.PI; //they spin on themselves on random direction
        direction = new Vector2D(Math.cos(dir), Math.sin(dir));
        position = new Vector2D(pos);


        //generate a random polygon for each asteroid for colision detection
        int nPoints = MIN_POINTS + (int)(Math.random()*(MAX_POINTS-MIN_POINTS));  //generate the possible number of points the shape has
        int[] px = new int[nPoints];  //px and py coordinates
        int[] py = new int[nPoints];

        for (int i=0; i<nPoints; i++){  //for all the number of points

            double theta = Math.PI * 2 * (i + Math.random())/ nPoints;  //calculate the angle of the specefic point
            double rad = MIN_RADIUS + Math.random() * (MAX_RADIUS - MIN_RADIUS); //randomly selecting the radius of the point

            if (!isLarge) rad *=2.0/3;  // we also want to scale down the radius if the asteeoid is small
            Vector2D point = Vector2D.polar(theta, rad); //then convert to cartisian cordinates
            //then store them in the polygon array x and y
            px[i] = (int)(point.x); py[i] = (int)(point.y);
        }
        polygon = new Polygon(px, py, nPoints);  //we create a new plygon
        Rectangle bounds = polygon.getBounds();  //that has specefic bounds
        radius = (bounds.getWidth() + bounds.getHeight())/2;  //and a given radius

        if (radius < 1) {
            System.out.println("Radius: "+ radius);
            for (int i = 0; i<nPoints; i++)
                System.out.println(px[i] + " " + py[i]);
        }
        rotationPerFrame = Math.random()  * 0.1;

        // Now compute scaleFactor so the sprite's bounding circle matches the radius
        int w = sprite.getWidth(null);
        int h = sprite.getHeight(null);

        // we assume the sprite is roughly square for practical purposes
        int maxDim = Math.max(w, h);

        // if we want the sprite's bounding circle to match diameter=2*radius:
        // then we do the following
        double tweakFactor = 0.8;  // Adjust this value (0.9 reduces size by 10%)
        this.scaleFactor = ((2.0 * radius) / maxDim) * tweakFactor;
        //divinding by max dim ensure that the sprites scales up correctly to the diameter, plus a tweaking scaling factor that i added, modify it as needed but the current one looks great




    }

    @Override
    public void draw(Graphics2D g) {
        AffineTransform at = g.getTransform();
        g.translate(position.x, position.y);
        double rot = direction.angle() + Math.PI / 2; //the asteroids are rotating on themwelsves
        g.rotate(rot);

        // he original image size
        int w = sprite.getWidth(null);
        int h = sprite.getHeight(null);

        // that we multiply by scaleFactor
        int scaledW = (int)(w * scaleFactor);
        int scaledH = (int)(h * scaleFactor);

        // finally we center the draw image and we are done
        g.drawImage(sprite, -scaledW / 2, -scaledH / 2, scaledW, scaledH, null);

        g.setTransform(at);
    }





    private void spawn() {
        for (int i = 0; i < 2; i++) {
            double vx = Math.random() * MAX_SPEED; //randomly generate velocities, that are later flipped in random direction
            if (Math.random() < 0.5) vx *= -1;
            double vy = Math.random() * MAX_SPEED;
            if (Math.random() < 0.5) vy *= -1;
            spawnedAsteroids.add(new Asteroid(game, new Vector2D(position.x, position.y), vx, vy, false)); //then add new smaller asteroids at the current position (useful when destroying)
        }

    }

    @Override
    public void hit() {
        super.hit(); //call the parent verison to handle default behaviour

        if (isLarge) {//play different sounds depending on the size of the asteroids
            SoundManager.play(SoundManager.bangMedium);
            spawn();
        } else {
            SoundManager.play(SoundManager.bangSmall);
        }

        if (!isLarge) { //explosion effect is only triggered for small ones
            game.explosion(this);
        }

        // Count how many MultiShotPowerUps are currently active (only two are allowed)
        int multiShotCount = 0;
        for (GameObject obj : game.objects) {
            if (obj instanceof MultiShotPowerUp) {
                multiShotCount++;
            }
        }

        // With a 15% probability, spawn a MultiShotPowerUp if fewer than 2 exist.
        if (Math.random() < 0.15 && multiShotCount < 2) {
            MultiShotPowerUp powerUp = new MultiShotPowerUp(game, new Vector2D(position));
            game.addGameObject(powerUp);
        }
    }


    @Override
    public boolean canCollide(GameObject other) {
        // I modifies slightly the collision, so basically it doesnt collied with any sort of enemy
        if (other instanceof Saucer || other instanceof TurretSaucer|| other instanceof MissileEnemy) {
            return false;
        }

        // If the other object is any kind of power-up or debuff, skip collision as well
        if (other instanceof ShieldPowerUp ||
                other instanceof MultiShotPowerUp ||
                other instanceof TimeSlowPowerUp ||
                other instanceof DoubleScorePowerUp ||
                other instanceof LifeBonusPowerUp ||
                other instanceof MissilePowerUp ||
                other instanceof ScrambleInputDebuff) {
            return false;
        }

        return true;  // Otherwise, allow collision.
    }


    public String toString() {
        return "Asteroid: " + super.toString();
    }

    public void update() {
        super.update();
        direction.rotate(rotationPerFrame); //proper rotation on itself

    }
}
