package code;

import utilities.Vector2D;

import java.awt.*;


import static code.Constants.DT;

public class Bullet extends GameObject {
    private double lifetime;    //bullets have a lifetime
    public static final int RADIUS = 2;  //a small radius (pixels)
    public static final int BULLET_LIFE = 1; // seconds
    public boolean firedByShip;  // so we can know wether it was fires by us or enemies

    public Bullet(Game g, Vector2D pos, Vector2D vel, boolean firedByShip) {  //constructor that initializes everything
        super(g, pos, vel, 2);
        this.lifetime = BULLET_LIFE;
        this.firedByShip = firedByShip;
    }

    @Override
    public void update() {
        super.update();
        lifetime -= DT;     //in each update cycle, the lifetime decreases by DT
        if (lifetime <= 0) dead = true;   // set to false if dead
    }

    @Override
    public void draw(Graphics2D g) {   //very simple draw method, simply draw them as a little white circle
        g.setColor(firedByShip ? Color.WHITE : Color.BLUE);
        g.fillOval((int) position.x - RADIUS, (int) position.y - RADIUS, 2 * RADIUS, 2 * RADIUS);


    }

    public String toString() {
        return "Bullet; " + super.toString();
    }
}
