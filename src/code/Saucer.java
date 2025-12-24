package code;

import java.awt.*;
import java.awt.geom.AffineTransform;

import static code.Constants.FRAME_HEIGHT;
import static code.Constants.FRAME_WIDTH;

import utilities.SoundManager;
import utilities.Vector2D;

public class Saucer extends  Ship{


    public Color colorBelt;
    public Saucer(Game g,Controller ctrl,Color colorBody,Color colorBelt){
        super(g,new Vector2D(FRAME_WIDTH*Math.random(),FRAME_HEIGHT*Math.random()),new Vector2D(0,-1),10);
        this.ctrl= ctrl;
        direction= new Vector2D(0,-1); //spawn facing upwards
        thrusting= false;
        bullet= null;
        color= colorBody;
        this.colorBelt= colorBelt;
    }

    @Override
    public void draw(Graphics2D g) {
        // save the current transform
        AffineTransform at= g.getTransform();
        g.translate(position.x,position.y);  //translate to saucers position

        double rot= direction.angle() + Math.PI / 2; //rotate based on the saucers direction
        g.rotate(rot);
        int drawSize= 45;

        // draw the image centered at the origin (which is now at position.x,position.y)
        g.drawImage(Constants.SAUCER_IMAGE,-drawSize / 2,-drawSize / 2,drawSize,drawSize,null);
        // estore the original transform
        g.setTransform(at);
    }




    @Override
    public void hit() {
        super.hit();
        SoundManager.play(SoundManager.bangMedium);  //sound when destroyed
        game.explosion(this);  //create destruction effect

        // Set a drop chance—for instance,a 30% chance overall to drop a power-up.
        if (Math.random()< 0.30) {
            //decide between a bonus multiplier or a shield.
            if (Math.random()< 0.5) {
                // Drop a DoubleScorePowerUp
                DoubleScorePowerUp bonus= new DoubleScorePowerUp(game,new Vector2D(position));
                game.addGameObject(bonus);
            } else {
                // dop a ShieldPowerUp
                ShieldPowerUp shield= new ShieldPowerUp(game,new Vector2D(position));
                game.addGameObject(shield);
            }
        }
    }
    @Override
    public boolean canCollide(GameObject other) {
        if (other instanceof Asteroid) {
            return false;
        }
        if (other instanceof Saucer) {
            return false;
        }
        return super.canCollide(other); //collides with everything exepts other saucers types,and asteroids
    }



}
