package code;

import utilities.Vector2D;

import java.awt.*;

public class Particle extends GameObject {  //did not modify this class
    public static final int PARTICLE_SPEED = 10;
    public static final int TTL = 3000;
    public static final double DRAG =  10;
    public static final int SIZE = 3;
    public final Color COLOR = Color.LIGHT_GRAY;

    int ttl;
    Color color;

    public Particle(Game g, Vector2D position, Vector2D velocity) {  //cretes particule with random color
        super(g, new Vector2D(position), random_velocity().add(velocity), SIZE);
        ttl = Constants.RANDOM.nextInt(TTL); //random lifespan
        color = COLOR;
    }

    public Particle(Game g, Vector2D position, Vector2D velocity, Color color) {  //create particle with particualr color
        super(g, new Vector2D(position), random_velocity().add(velocity), SIZE);
        ttl = Constants.RANDOM.nextInt(TTL);  //random lifespan
        this.color = color;
    }

    public static Vector2D random_velocity() {  //generate random velocity
        return Vector2D.polar(Math.random() * 2 * Math.PI, Math.abs(Constants.RANDOM.nextGaussian() * PARTICLE_SPEED));
    }

    public void update() {
        super.update();
        ttl -= Constants.DELAY;
        if (ttl<=0) dead = true;  //removes particule after the life span ends
    }

    public void draw(Graphics2D g) {
        g.setColor(color);
        g.fillOval((int)position.x, (int)position.y, SIZE, SIZE);
    }

    public void hit(){

    }

    @Override  //cannot collide with anything
    public boolean canCollide(GameObject other) {
        return false;
    }
}
