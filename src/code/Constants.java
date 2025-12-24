package code;
import utilities.ImageManager;

import java.awt.*;
import java.io.IOException;
import java.util.Random;

public class Constants {
    public static final int FRAME_HEIGHT = 480;
    public static final int FRAME_WIDTH = 640;
    public static final Dimension FRAME_SIZE = new Dimension(FRAME_WIDTH, FRAME_HEIGHT);
    public static final int DELAY = 20;  // milliseconds
    public static final double DT = DELAY/1000.0;  // seconds
    public static final int N_INITIAL_ASTEROIDS =5 ;

    public static Image  ASTEROID2,ASTEROID1, MILKYWAY1, SHIP, LEVEL1,LEVEL2,LEVEL3,LEVEL4,LEVEL5,MULTISHOT_IMAGE,LIFE_IMAGE,SHIELD_IMAGE
            ,MISSILE_IMAGE, DOUBLE_SCORE, SCRAMBLE, TIME, MISSILE_ENEMY,TURRET, SAUCER_IMAGE ;  //Name of the variables of all the images used
    static {
        try { //name of the pngs
            ASTEROID1 = ImageManager.loadImage("asteroid1");
            ASTEROID2 = ImageManager.loadImage("asteroid2");
            SHIP = ImageManager.loadImage("ship");

            //Power ups
            MULTISHOT_IMAGE = ImageManager.loadImage("multishot");
            LIFE_IMAGE = ImageManager.loadImage("life");
            SHIELD_IMAGE = ImageManager.loadImage("shield");
            MISSILE_IMAGE = ImageManager.loadImage("missile");
            DOUBLE_SCORE = ImageManager.loadImage("score");
            SCRAMBLE = ImageManager.loadImage("scramble");
            TIME = ImageManager.loadImage("time");
            MISSILE_ENEMY = ImageManager.loadImage("missileEnemy");
            TURRET = ImageManager.loadImage("turret");
            SAUCER_IMAGE = ImageManager.loadImage("saucer");

            //levels
            LEVEL1 = ImageManager.loadImage("level1");
            LEVEL2 = ImageManager.loadImage("level2");
            LEVEL3 = ImageManager.loadImage("level3");
            LEVEL4 = ImageManager.loadImage("level4");
            LEVEL5 = ImageManager.loadImage("level5");
            MILKYWAY1 = ImageManager.loadImage("milkyway1");
        } catch (IOException e) { e.printStackTrace(); }
    }
    public static Random RANDOM = new Random();
}
