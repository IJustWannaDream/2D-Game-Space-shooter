package code;

import utilities.Vector2D;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Explosion extends GameObject {
    private ExplosionAnimation anim;
    private double scale;

    public Explosion(Game game, Vector2D position) {
        // radius can be small since we don't really collide with anything (this could lead to a  potential reaction...)
        super(game, position, new Vector2D(0,0), 0);
        anim = new ExplosionAnimation();  //We use our animation class (check it for exlanation)

        this.scale = 0.5;// i had to scale it so it properly fits
    }

    @Override
    public void update() {
        anim.update(); //call the update of the animation class
        // If animation is done, kill this object
        if (anim.isDone()) {
            this.dead = true;
        }
    }


    //the method basically draw the current fram of the explosion
    @Override
    public void draw(Graphics2D g) {
        BufferedImage frame = anim.getCurrentFrame();  //it retrieves it thannks to a helper method

        AffineTransform at = g.getTransform();  //save the current transformation state
        g.translate(position.x, position.y);
        // Scale if
        g.scale(scale, scale);

        // Center the explosion so it draws around the position
        int w = frame.getWidth();
        int h = frame.getHeight();
        g.drawImage(frame, -w/2, -h/2, null);

        g.setTransform(at);  //restore the previous state to avoid affecting other objects
    }

    @Override
    public void hit() {
        // Explosion doesn't need collision logic
    }
    @Override
    public void collisionHandling(GameObject other) {
        // do nothing, so no one gets "hit"
    }


}
