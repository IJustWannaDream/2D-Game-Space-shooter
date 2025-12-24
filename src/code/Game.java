package code;

import utilities.JEasyFrame;
import utilities.SoundManager;
import utilities.Vector2D;

import javax.sound.sampled.Clip;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    public List<GameObject> objects;
    public List<Ship> ships;  //list that holds all the ships in the game
    public List<GameObject> objectsToAdd =new ArrayList<>();  //copy array used to avoid thread exceptions

    public List<Particle> particles;  //list that holds the particles
    PlayerShip playerShip;
    Keys ctrl;
    Controller controller;
    public static int level =0; // i choose level 0 because the method new level when called,increments of 1 level

    private boolean lifeBonusSpawned =false; //ensure that lives are spawned only once per level

    public static int score =0;

    public static int lives =5;  // for balance
    public static boolean gameOver =false;
    private static final int SHIELD_RESPAWN_DELAY =350; // number of update cycles to wait

    public double timeMultiplier =1.0;               // globla multiplier for time,allows to reset the time when the time slow power up is off
    public int timeSlowTimer =0;                       // Timer for time slow duration
    public static final int TIME_SLOW_DURATION =250;   // Duration in frames
    public static final double TIME_SLOW_FACTOR =0.2;   // slow time to 20%

    public static boolean doubleScoreActive =false; //flag for the double score power up
    public static int doubleScoreTimer =0;  //time to keep track of how long it it active
    public static final int DOUBLE_SCORE_DURATION =150; // we used frames
    public List<Star> stars =new ArrayList<>();  //list that holds the stars for the parallax effect
    public transient boolean paused =false;  //flag for wether the game was paused or not
    public transient String pauseMessage ="";
    public transient boolean showTitle =true;
    public transient boolean showInstructions =false; // Whether to show the instructions overlay
    public transient boolean devMode =false;  //flag for deve modee

    public float musicVolume =0.5f; // 50% volume by default
    public Clip titleMusicClip;    // reference to the title screen music clip
    private Clip timeStopClip; // for time slow sound
    public String powerUpMessage ="";
    public int powerUpMessageTimer =0; // in  frames









    public Game() {
        objects =new ArrayList<>();
        ships =new ArrayList<>();
        particles =new ArrayList<>();  //sets up all the ship,objects,and ships

        // Basic controller setup
        ctrl =new Keys(this);
        controller =ctrl;


        // I modified the constructor so that it first creates the basic objecgts first
        playerShip =new PlayerShip(this,controller);
        objects.add(playerShip);
        ships.add(playerShip);



        //for loop that renders the star: give random value to the coordinates and z "the distance from the screen" for a 3d effect
        for (int i =0; i < 100; i++) {
            double x =Math.random() * Constants.FRAME_WIDTH;
            double y =Math.random() * Constants.FRAME_HEIGHT;
            double z =1 + Math.random() * 4; // z will vary from 1 to 5 (1 =closest,5 =farthest)
            stars.add(new Star(x,y,z));
        }

    }


    public void newLevel() {
        level++;  // Increment level
        try {
            Thread.sleep(1000);
        } catch (Exception e) {
            // Handle exception if necessary
        }

        synchronized (Game.class) {
            // Clear previous objects,ships,and particles
            objects.clear();
            ships.clear();
            particles.clear();

            if (level ==1) {
                // For level's 1 formation
                double centerX =Constants.FRAME_WIDTH / 2.0;  //we get the coordinates of the ceter
                double centerY =Constants.FRAME_HEIGHT / 2.0;
                double ringRadius =150;  //and set a distance from the center
                int numAsteroids =20;  //and a number of total asteroids

                for (int i =0; i < numAsteroids; i++) {
                    double angle =2 * Math.PI * i / numAsteroids;
                    double x =centerX + ringRadius * Math.cos(angle);  //each asteroid will have a specefic angle,that we will slow increase,making the circular form
                    double y =centerY + ringRadius * Math.sin(angle);

                    //for level 1 asteroids have no initial velocity
                    double vx =0;
                    double vy =0;
                    objects.add(new Asteroid(this,new Vector2D(x,y),vx,vy,true));
                }
            } else if (level ==2) {
                // Level 2 formation:
                // Four triangle formations of asteroids in the four corners
                int triangleRows =3;  // Each triangle: row 1:1,row 2:2,row 3:3 asteroids.
                double horizontalSpacing =30; //distance between an asteroids and another between rows and colum
                double verticalSpacing =30;

                // Top-left triangle:
                {
                    double baseX =50;   // Offset from left edge and the top
                    double baseY =50;
                    for (int i =0; i < triangleRows; i++) {  //for the 3 rows
                        int numInRow =i + 1;
                        double y =baseY + i * verticalSpacing; //we use a famous printing pattern that allows you to draw triangles
                        double rowWidth =(numInRow -1) * horizontalSpacing;  //represents the number of asteroids in one row
                        double startX =baseX -rowWidth / 2.0;  //this is just the coordinates to know where to start the printing
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;  //now for each  column j ,you update the start position of the printing
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // similar logic used here
                {
                    double baseX =Constants.FRAME_WIDTH -50;
                    double baseY =50;
                    for (int i =0; i < triangleRows; i++) {
                        int numInRow =i + 1;
                        double y =baseY + i * verticalSpacing;
                        double rowWidth =(numInRow -1) * horizontalSpacing;
                        double startX =baseX -rowWidth / 2.0;
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // similar again
                {
                    double baseX =50;
                    double baseY =Constants.FRAME_HEIGHT -50;
                    for (int i =0; i < triangleRows; i++) {
                        int numInRow =i + 1;
                        double y =baseY -i * verticalSpacing;  // Move upward.
                        double rowWidth =(numInRow -1) * horizontalSpacing;
                        double startX =baseX -rowWidth / 2.0;
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // similar again
                {
                    double baseX =Constants.FRAME_WIDTH -50;
                    double baseY =Constants.FRAME_HEIGHT -50;
                    for (int i =0; i < triangleRows; i++) {
                        int numInRow =i + 1;
                        double y =baseY -i * verticalSpacing;
                        double rowWidth =(numInRow -1) * horizontalSpacing;
                        double startX =baseX -rowWidth / 2.0;
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // Add 2 saucers: one near each edge,using AimNShoot so they only aim at the player.


                // Left saucer:
                {
                    AimNShoot aimController =new AimNShoot(this);  //initilize the aim and shoot controller object
                    Saucer s =new Saucer(this,aimController,Color.PINK,Color.WHITE);  //at the begining i was using the previous version that requires two colors in the constructor,however after updating it,bow it doesnt use any
                    aimController.setShip(s);  //we set the controller to be on the saucers ship
                    s.position =new Vector2D(50,Constants.FRAME_HEIGHT / 2.0);  //has an offset from the edge of the screen,but in the missile columns
                    objects.add(s);
                    ships.add(s);  //add it to our list
                }
                // Right saucer:
                {
                    AimNShoot aimController =new AimNShoot(this);
                    Saucer s =new Saucer(this,aimController,Color.PINK,Color.WHITE);
                    aimController.setShip(s);
                    s.position =new Vector2D(Constants.FRAME_WIDTH -50,Constants.FRAME_HEIGHT / 2.0);  //everything remains the same however note that the x coordinates initilization is different
                    objects.add(s);
                    ships.add(s);
                }
            }
            else if (level ==3) {
                //Level 3 fomatio now
                // Spawn asteroid formations (triangle formations in the four corners).
                int triangleRows =7;          
                double horizontalSpacing =30;  //again this uses a fairly similar logic to what we had above in level two ,so you can just skip this bith
                double verticalSpacing =30;

                // Top-left triangle:
                {
                    double baseX =50;   
                    double baseY =50;   
                    for (int i =0; i < triangleRows; i++) {
                        int numInRow =i + 1;
                        double y =baseY + i * verticalSpacing;
                        double rowWidth =(numInRow -1) * horizontalSpacing;
                        double startX =baseX -rowWidth / 2.0;
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // Top-right triangle:
                {
                    double baseX =Constants.FRAME_WIDTH -50;
                    double baseY =50;
                    for (int i =0; i < triangleRows; i++) {
                        int numInRow =i + 1;
                        double y =baseY + i * verticalSpacing;
                        double rowWidth =(numInRow -1) * horizontalSpacing;
                        double startX =baseX -rowWidth / 2.0;
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // Bottom-left triangle:
                {
                    double baseX =50;
                    double baseY =Constants.FRAME_HEIGHT -50;
                    for (int i =0; i < triangleRows; i++) {
                        int numInRow =i + 1;
                        double y =baseY -i * verticalSpacing;  // Move upward.
                        double rowWidth =(numInRow -1) * horizontalSpacing;
                        double startX =baseX -rowWidth / 2.0;
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // Bottom-right triangle:
                {
                    double baseX =Constants.FRAME_WIDTH -50;
                    double baseY =Constants.FRAME_HEIGHT -50;
                    for (int i =0; i < triangleRows; i++) {
                        int numInRow =i + 1;
                        double y =baseY -i * verticalSpacing;
                        double rowWidth =(numInRow -1) * horizontalSpacing;
                        double startX =baseX -rowWidth / 2.0;
                        for (int j =0; j < numInRow; j++) {
                            double x =startX + j * horizontalSpacing;
                            objects.add(new Asteroid(this,new Vector2D(x,y),0,0,true));
                        }
                    }
                }

                // Now we want to spaw two saucers at the right and left of the screen
                double centerX =Constants.FRAME_WIDTH / 2.0;  //get the coordinates of the missile
                double centerY =Constants.FRAME_HEIGHT / 2.0;
                double turretOffset =150;  //and do an offset

                // Static turret enemies (TurretSaucer) remain still,hwoever will target any nearby player shi^p object and continouesly shoots at it
                {
                    AimNShoot aimController =new AimNShoot(this);  //it uses aimn shoot as a controller
                    TurretSaucer turret =new TurretSaucer(this,aimController,Color.GREEN,Color.WHITE);
                    aimController.setShip(turret);  //set up the controller
                    turret.position =new Vector2D(centerX -turretOffset,centerY);  //setup the left saucer
                    objects.add(turret);
                    ships.add(turret);
                }
                {  //then similar logic for the right saucer
                    AimNShoot aimController =new AimNShoot(this);
                    TurretSaucer turret =new TurretSaucer(this,aimController,Color.GREEN,Color.WHITE);
                    aimController.setShip(turret);
                    turret.position =new Vector2D(centerX + turretOffset,centerY);
                    objects.add(turret);
                    ships.add(turret);
                }

                // Moving saucer enemy that also tracks the player
                {
                    AimNShoot aimController =new AimNShoot(this);  //similar logic to setup the ship and the controller
                    Saucer movingSaucer =new Saucer(this,aimController,Color.PINK,Color.WHITE);
                    aimController.setShip(movingSaucer);
                    // Spawn at the left edge,centered vertically
                    movingSaucer.position =new Vector2D(50,centerY);
                    movingSaucer.velocity =new Vector2D(50,0);  //giving him a very slight initial velocity 
                    objects.add(movingSaucer);
                    ships.add(movingSaucer);
                }

            }else if (level ==4) {
                // Level 4 has a border of asteroids and a fix amount of enemies spawned,restricting the warp at first
                int margin =30;   // distance from the screen edge for the border
                int spacing =40;  //spacing between asteroids along the border

                // top edge from the left to right
                for (int x =margin; x <=Constants.FRAME_WIDTH -margin; x +=spacing) { //this code is straightforward, so no in depth explanation need here
                    objects.add(new Asteroid(this,new Vector2D(x,margin),0,0,true));
                }
                // Bbottom edge
                for (int x =margin; x <=Constants.FRAME_WIDTH -margin; x +=spacing) {
                    objects.add(new Asteroid(this,new Vector2D(x,Constants.FRAME_HEIGHT -margin),0,0,true));
                }
                // Left edge
                for (int y =margin + spacing; y <=Constants.FRAME_HEIGHT -margin -spacing; y +=spacing) {
                    objects.add(new Asteroid(this,new Vector2D(margin,y),0,0,true));
                }
                // Right edge
                for (int y =margin + spacing; y <=Constants.FRAME_HEIGHT -margin -spacing; y +=spacing) {
                    objects.add(new Asteroid(this,new Vector2D(Constants.FRAME_WIDTH -margin,y),0,0,true));
                }

                //spawn enemies
                double centerX =Constants.FRAME_WIDTH / 2.0;
                double centerY =Constants.FRAME_HEIGHT / 2.0;

                // Missile Enemies *2: at the top and the bottom
                {
                    // Top missile enemy.
                    AimNShoot aimController =new AimNShoot(this);
                    MissileEnemy missileEnemy =new MissileEnemy(this,aimController,Color.ORANGE,Color.BLACK);
                    aimController.setShip(missileEnemy);
                    // Place it near the top-center,slightly inside the border, the difference is the the slight offset in y
                    missileEnemy.position =new Vector2D(centerX,margin + 20);
                    objects.add(missileEnemy);
                    ships.add(missileEnemy);
                }
                {
                    // Bottom missile enemy , again similar logic
                    AimNShoot aimController =new AimNShoot(this);
                    MissileEnemy missileEnemy =new MissileEnemy(this,aimController,Color.ORANGE,Color.BLACK);
                    aimController.setShip(missileEnemy);
                    missileEnemy.position =new Vector2D(centerX,Constants.FRAME_HEIGHT -margin -20);
                    objects.add(missileEnemy);
                    ships.add(missileEnemy);
                }

                // Turret Enemies *2 now:
                {
                    // Left turret enemy:
                    AimNShoot aimController =new AimNShoot(this);
                    TurretSaucer turret =new TurretSaucer(this,aimController,Color.GREEN,Color.WHITE);
                    aimController.setShip(turret);
                    // place it near the left border
                    turret.position =new Vector2D(margin + 20,centerY);
                    objects.add(turret);
                    ships.add(turret);
                }
                {
                    // Right turret enemy
                    AimNShoot aimController =new AimNShoot(this);
                    TurretSaucer turret =new TurretSaucer(this,aimController,Color.GREEN,Color.WHITE);
                    aimController.setShip(turret);
                    turret.position =new Vector2D(Constants.FRAME_WIDTH -margin -20,centerY);
                    objects.add(turret);
                    ships.add(turret);
                }

            }
            else if (level ==5) {
                // So for level 5, we first spawn asteroids on the borders
                int margin =20;    // Distance from screen edge and spacinf between asteroids
                int spacing =30;

                // similar logic as leve4...
                for (int x =margin; x <=Constants.FRAME_WIDTH -margin; x +=spacing) {
                    objects.add(new Asteroid(this,new Vector2D(x,margin),0,0,true));
                }
                for (int x =margin; x <=Constants.FRAME_WIDTH -margin; x +=spacing) {
                    objects.add(new Asteroid(this,new Vector2D(x,Constants.FRAME_HEIGHT -margin),0,0,true));
                }
                for (int y =margin + spacing; y <=Constants.FRAME_HEIGHT -margin -spacing; y +=spacing) {
                    objects.add(new Asteroid(this,new Vector2D(margin,y),0,0,true));
                }
                for (int y =margin + spacing; y <=Constants.FRAME_HEIGHT -margin -spacing; y +=spacing) {
                    objects.add(new Asteroid(this,new Vector2D(Constants.FRAME_WIDTH -margin,y),0,0,true));
                }

                // spawn the enemies at fixed positions
                double centerX =Constants.FRAME_WIDTH / 2.0;
                double centerY =Constants.FRAME_HEIGHT / 2.0;

                // MissileEnemies: one at the center, and one slighly below the center
                //Similar enemy spawning logic, i dont want to overflow the code with repetitive comments
                {
                    AimNShoot aimController =new AimNShoot(this);
                    MissileEnemy missileEnemyTop =new MissileEnemy(this,aimController,Color.ORANGE,Color.BLACK);
                    aimController.setShip(missileEnemyTop);
                    missileEnemyTop.position =new Vector2D(centerX,margin + 45); // near top edge as you can see with the y coordinates of the vector
                    objects.add(missileEnemyTop);
                    ships.add(missileEnemyTop);
                }
                {
                    AimNShoot aimController =new AimNShoot(this);
                    MissileEnemy missileEnemyBottom =new MissileEnemy(this,aimController,Color.ORANGE,Color.BLACK);
                    aimController.setShip(missileEnemyBottom);
                    missileEnemyBottom.position =new Vector2D(centerX,Constants.FRAME_HEIGHT -margin -30); // this  one is  near bottom edge
                    objects.add(missileEnemyBottom);
                    ships.add(missileEnemyBottom);
                }

                // TurretSaucers *2 : left and right center for each of them
                {
                    AimNShoot aimController =new AimNShoot(this);
                    TurretSaucer turretLeft =new TurretSaucer(this,aimController,Color.GREEN,Color.WHITE);
                    aimController.setShip(turretLeft);
                    turretLeft.position =new Vector2D(margin + 30,centerY);
                    objects.add(turretLeft);
                    ships.add(turretLeft);
                }
                {
                    AimNShoot aimController =new AimNShoot(this);
                    TurretSaucer turretRight =new TurretSaucer(this,aimController,Color.GREEN,Color.WHITE);
                    aimController.setShip(turretRight);
                    turretRight.position =new Vector2D(Constants.FRAME_WIDTH -margin -30,centerY);
                    objects.add(turretRight);
                    ships.add(turretRight);
                }

                // Spawn NORMAL saucers that shoots normally
                {
                    Saucer regularSaucer1 =new Saucer(this,new RandomAction(),Color.PINK,Color.WHITE);
                    regularSaucer1.position =new Vector2D(centerX -100,centerY -50);
                    objects.add(regularSaucer1);
                    ships.add(regularSaucer1);
                }
                {
                    Saucer regularSaucer2 =new Saucer(this,new RandomAction(),Color.PINK,Color.WHITE);
                    regularSaucer2.position =new Vector2D(centerX + 100,centerY + 50);
                    objects.add(regularSaucer2);
                    ships.add(regularSaucer2);
                }

            }



            else {
                //I wanted to make use of procedural generation so:
                // For levels higher than 2,I use my defautl spawning behaviour, at this point the goal is just to survive (this is the spawning logic of the lab)
                for (int i =0; i < Constants.N_INITIAL_ASTEROIDS + 2 * (level -1); i++) {
                    double x =Constants.RANDOM.nextInt(Constants.FRAME_WIDTH);
                    double y =Constants.RANDOM.nextInt(Constants.FRAME_HEIGHT);
                    double vx =Constants.RANDOM.nextDouble() * Asteroid.MAX_SPEED * (Constants.RANDOM.nextBoolean() ? 1 : -1);
                    double vy =Constants.RANDOM.nextDouble() * Asteroid.MAX_SPEED * (Constants.RANDOM.nextBoolean() ? 1 : -1);
                    objects.add(new Asteroid(this,new Vector2D(x,y),vx,vy,true));
                }

                addSaucers();
                objects.add(new ShieldPowerUp(this,new Vector2D(Constants.RANDOM.nextInt(Constants.FRAME_WIDTH),
                        Constants.RANDOM.nextInt(Constants.FRAME_HEIGHT))));
                objects.add(new LifeBonusPowerUp(this,new Vector2D(Constants.RANDOM.nextInt(Constants.FRAME_WIDTH),
                        Constants.RANDOM.nextInt(Constants.FRAME_HEIGHT))));
                objects.add(new MultiShotPowerUp(this,new Vector2D(Constants.RANDOM.nextInt(Constants.FRAME_WIDTH),
                        Constants.RANDOM.nextInt(Constants.FRAME_HEIGHT))));
            }
            // create and add the player's ship
            playerShip =new PlayerShip(this,controller);
            objects.add(playerShip);
            ships.add(playerShip);

            // For Level 2  and 4 only: add a new LifeBonusPowerUp next to the ship, once only
            if ((level ==2 || level ==4) && !lifeBonusSpawned) {
                double offsetX =50; // 50 pixels to the right of the ship,
                double offsetY =0;  // and same vertical level
                LifeBonusPowerUp lifePU =new LifeBonusPowerUp(this,new Vector2D(playerShip.position.x + offsetX,playerShip.position.y + offsetY));
                objects.add(lifePU);
                lifeBonusSpawned =true;  //turn the flag on so that it wond be turned again
            }
        }
    }


    public void newLife() {  //method that handles losing a life
        try {
            Thread.sleep(1000);
        } catch (Exception e) { }

        synchronized (Game.class) {
            // we clear all the objects first
            objects.clear();
            ships.clear();
            particles.clear();

            if (level ==1) {
                //we just reinilize the formation
                double centerX =Constants.FRAME_WIDTH / 2.0;
                double centerY =Constants.FRAME_HEIGHT / 2.0;
                double ringRadius =150;  // distance from the center
                int numAsteroids =25;

                for (int i =0; i < numAsteroids; i++) {
                    double angle =2 * Math.PI * i / numAsteroids;
                    double x =centerX + ringRadius * Math.cos(angle);
                    double y =centerY + ringRadius * Math.sin(angle);

                    double vx =0;  // stable formation
                    double vy =0;
                    objects.add(new Asteroid(this,new Vector2D(x,y),vx,vy,true));
                }
            } else {
                // For levels above 1,we want to restart the same level formation
                // Since newLevel() always increments,we decrement level first:
                level--;
                newLevel();
                return;  // newLevel() has handled respawning
            }

            // without forgetting to add the player ship again
            playerShip =new PlayerShip(this,controller);
            objects.add(playerShip);
            ships.add(playerShip);
            SoundManager.play(SoundManager.extraShip); //play this sound when respawning
        }
    }

    private void addSaucers() { //method to add saucers
        for (int i =0; i < 3; i++) {
            Controller ctrl =(i % 3 !=0 ? new RandomAction() : new AimNShoot(this)); //new saucers are randomly assigned to a controller
            Color colorBody =(i % 3 !=0 ? Color.PINK : Color.GREEN);  //again, i added the sprites at the end of the development and forgot to update the construcotr
            Random r =new Random();  //initilize a random generator
            Vector2D s =new Vector2D(
                    r.nextInt(Constants.FRAME_WIDTH),
                    r.nextInt(Constants.FRAME_HEIGHT));  //basically give a random position to it
            Ship saucer =new Saucer(this,ctrl,colorBody,Color.white);
            if (i % 3 ==0) { //if this is equal to 0
                ((AimNShoot) ctrl).setShip(saucer);  //then the controller we assign to the saucer is aim and shoot
                //Move the sauver if too close from the ship
                Vector2D posDiff =new Vector2D(saucer.position).subtract(playerShip.position);
                if (posDiff.mag() < AimNShoot.SHOOTING_DISTANCE) {
                    saucer.position =new Vector2D(playerShip.position).addScaled(posDiff.normalise(),AimNShoot.SHOOTING_DISTANCE * 0.75); //we also modify the shooting distance
                }
            }
            objects.add(saucer);
            ships.add(saucer);  //then add our objects
        }
    }

    public static void main(String[] args) {
        Game game =new Game();
        game.titleMusicClip =SoundManager.getClip("AdhesiveWombat - Night Shade");
        game.musicVolume =0.4f; //initial music volume setup
        SoundManager.setVolume(game.titleMusicClip,game.musicVolume);
        game.titleMusicClip.loop(Clip.LOOP_CONTINUOUSLY);  //so that the music loops
        game.newLevel();
        View view =new View(game);
        new JEasyFrame(view,"Game with AI").addKeyListener(game.ctrl);  //assign the controller to the frame
        while (!gameOver) {  //game loop
            if (!game.paused) {
                game.update();
                game.updateParticles();
            }
            view.repaint();
            try {
                Thread.sleep(Constants.DELAY);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void update() {
        // process collision between pair of objects
        for (int i =0; i < objects.size(); i++) {
            GameObject o1 =objects.get(i);
            for (int j =i + 1; j < objects.size(); j++) {
                GameObject o2 =objects.get(j);
                o1.collisionHandling(o2); //helper method that does the check for us
            }
        }

        List<GameObject> alive =new ArrayList<>();
        boolean noAsteroids =true;
        boolean noShip =true;
        // update each object and collect new ones
        for (GameObject o : objects) {
            o.update();
            if (o instanceof Asteroid) {
                noAsteroids =false;  //this is the flag that allows the player to move to another level, it constatly check its state
                Asteroid a =(Asteroid) o;
                if (!a.spawnedAsteroids.isEmpty()) {  // if asteroids are still remaining
                    alive.addAll(a.spawnedAsteroids);// we add the alive asteroids to our alive list
                    a.spawnedAsteroids.clear();
                }
            } else if (o instanceof PlayerShip) {
                noShip =false; //flag that we are still alive
            }
            if (!o.dead) {
                alive.add(o);//any object not dead is added
            }
            // bullets included
            for (Ship s : ships) {
                if (s.bullet !=null) {
                    alive.add(s.bullet);
                    s.bullet =null;
                }
            }
        }

        //finally we merge all of the updated objects
        synchronized (Game.class) {
            objects.clear();
            objects.addAll(alive);
            objects.addAll(objectsToAdd);
            objectsToAdd.clear();
        }

        // update the time slow timer,resetting timeMultiplier when finished
        if (timeSlowTimer > 0) {
            timeSlowTimer--;
            if (timeSlowTimer <=0) {
                timeMultiplier =1.0;
                // Stop the time slow sound when the effect ends
                if (timeStopClip !=null) {
                    timeStopClip.stop();
                    timeStopClip.close();
                    timeStopClip =null;
                }
            }
        }

        // pduate the double score timer
        if (doubleScoreTimer > 0) {
            doubleScoreTimer--;
            if (doubleScoreTimer <=0) {
                doubleScoreActive =false;  //when ended turn off the flag
            }
        }

        if (noAsteroids && level > 0) {
            newLevel();  //this line of code is the one that ensures progression to another level when no asteroids is left
        }
        else if (noShip) {
            newLife(); //if the play is dead call the new life method
        }
        // Decrement power-up message timer
        if (powerUpMessageTimer > 0) {
            powerUpMessageTimer--;
            if (powerUpMessageTimer ==0) {
                powerUpMessage ="";
            }
        }
    }

    void updateParticles() {  //remained untouched
        List<Particle> alive =new ArrayList<Particle>();
        for (Particle p:particles) {
            p.update();
            if (!p.dead)
                alive.add(p); //appears only when the object isd ead

        }
        synchronized (Game.class) {
            particles.clear();
            particles.addAll(alive);
        }
    }

    public void explosion(GameObject object) {
        if (object instanceof Ship) {
            for (int i =0; i < 100; i++) {
                Particle p =new Particle(this,object.position,object.velocity,((Ship) object).color);
                particles.add(p); //we still keep particles when a a ship dies

            }
            Explosion boom =new Explosion(this,new Vector2D(object.position));
            objectsToAdd.add(boom); //and add an explosion to it
        }

        else{  //the else statement represents the asteroids...
            for (int i =0; i<100; i++) {
                Particle p =new Particle(this,object.position,object.velocity);
                particles.add(p);

            }
        }
    }

    public static void incScore(int inc) {
        if (doubleScoreActive) {  //when the double power up is active we double it up
            inc *=2;
        }
        score +=inc;
        System.out.println("Score " + score);

    }


    public static void loseLife() { //triggered when dead
        lives--;
        if (lives ==0) {
            gameOver =true;
            int currentHighScore =HighScoreManager.getHighScore();
            if (score > currentHighScore) {
                HighScoreManager.saveHighScore(score);
                System.out.println("New highscore: " + score);
            }
        }
    }


    public static int getScore() {
        return score;
    }

    public static int getLevel() {
        return level;
    }

    public static int getLives() {
        return lives;
    }


    public void shieldPickupEffect(Vector2D pos) {
        // Spawn 50 particles with a custom color for the shield pickup effect, this helps the player to knows that he picked it up
        for (int i =0; i < 50; i++) {
            // then enerate a random velocity for each particle.
            Vector2D randomVel =Vector2D.polar(Math.random() * 2 * Math.PI,Math.random() * Particle.PARTICLE_SPEED);
            Particle p =new Particle(this,new Vector2D(pos),randomVel,Color.MAGENTA);
            particles.add(p);
        }
    }
    public void multiShotPickupEffect(Vector2D pos) {//same logic as the above method
        for (int i =0; i < 50; i++) {
            Vector2D randomVel =Vector2D.polar(Math.random() * 2 * Math.PI,Math.random() * Particle.PARTICLE_SPEED);
            Particle p =new Particle(this,new Vector2D(pos),randomVel,Color.YELLOW);
            particles.add(p);
        }
    }
    public void addGameObject(GameObject obj) {
        objectsToAdd.add(obj);
    }

    public void activateTimeSlow() {
        timeMultiplier =TIME_SLOW_FACTOR; //look above to find this variable
        timeSlowTimer =TIME_SLOW_DURATION;
        // start the time stop sound:
        if (timeStopClip ==null) { // only start if not already playing
            timeStopClip =SoundManager.getClip("time_stop");
            if (timeStopClip !=null) {
                timeStopClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
        System.out.println("Time slow activated!");
    }

    public void timeSlowPickupEffect(Vector2D pos) {
        // Spawn 50 particles with a cyan (i picked the colors randomly, there is no significant meaning for that)
        for (int i =0; i < 50; i++) {
            Vector2D randomVel =Vector2D.polar(Math.random() * 2 * Math.PI,Math.random() * Particle.PARTICLE_SPEED);
            Particle p =new Particle(this,new Vector2D(pos),randomVel,Color.CYAN);
            particles.add(p);
        }
    }

    public void activateDoubleScore() {
        doubleScoreActive =true;
        doubleScoreTimer =DOUBLE_SCORE_DURATION;
        System.out.println("Double Score Activated!");
    }

    public void doubleScorePickupEffect(Vector2D pos) {//same logic for all other particle effects
        for (int i =0; i < 50; i++) {
            Vector2D randomVel =Vector2D.polar(Math.random() * 2 * Math.PI,Math.random() * Particle.PARTICLE_SPEED);
            Particle p =new Particle(this,new Vector2D(pos),randomVel,new Color(255,215,0));
            particles.add(p);
        }
    }
    public void lifeBonusPickupEffect(Vector2D pos) {//same here
        for (int i =0; i < 50; i++) {
            Vector2D randomVel =Vector2D.polar(Math.random() * 2 * Math.PI,Math.random() * Particle.PARTICLE_SPEED);
            Particle p =new Particle(this,new Vector2D(pos),randomVel,Color.GREEN);
            particles.add(p);
        }
    }

    public void scramblePickupEffect(Vector2D pos) {//and here as well
        Color blueSea =new Color(0,70,140);
        for (int i =0; i < 50; i++) {
            Vector2D randomVel =Vector2D.polar(Math.random() * 2 * Math.PI,Math.random() * Particle.PARTICLE_SPEED);
            Particle p =new Particle(this,new Vector2D(pos),randomVel,blueSea);
            particles.add(p);
        }
    }
    public void missilePickupEffect(Vector2D pos) {//also here...
        for (int i =0; i < 50; i++) {
            Vector2D randomVel =Vector2D.polar(Math.random() * 2 * Math.PI,Math.random() * Particle.PARTICLE_SPEED);
            Particle p =new Particle(this,new Vector2D(pos),randomVel,Color.ORANGE);
            particles.add(p);
        }
    }




    public static void addLife() {
        lives++;
        System.out.println("Life added! Total lives: " + lives);
    }

    public void setPowerUpMessage(String message,int duration) {  //makes sure that the message only stays for a limited amount of time
        this.powerUpMessage =message;
        this.powerUpMessageTimer =duration; // e.g.,100 cycles
    }



}

