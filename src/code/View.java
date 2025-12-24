package code;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;

import static code.Constants.FRAME_WIDTH;
import static code.Constants.FRAME_HEIGHT;

public class View extends JComponent {
    public static final Color BG_COLOR = Color.BLACK;
    private Game game; //we create a game instance
    Image im = Constants.MILKYWAY1;
    AffineTransform bgTransf;

    public View(Game game){  //initilize the variables with the correct width and height
        this.game = game;
        double imWidth = im.getWidth(null); //get the background image dimensions
        double imHeight = im.getHeight(null);
        double stretchx = imWidth > FRAME_WIDTH ? FRAME_WIDTH / imWidth : 1;  //get the correct scaling factor, based on the height and width of the frime
        double stretchy = imHeight > FRAME_HEIGHT ? FRAME_HEIGHT / imHeight : 1;
        bgTransf = new AffineTransform();
        bgTransf.scale(stretchx, stretchy); //strech the images as needed

    }
    @Override
    public void paintComponent(Graphics g0) {//to know which section gets triggered, i have implemented helper methods in the game class that turn flags on
        Graphics2D g = (Graphics2D) g0;

        //get the image background based on the game state
        Image bgImage;
        if (game.showTitle) {
            bgImage = Constants.LEVEL5;
        } else {
            bgImage = getBackgroundImage(); // we use the helper method defined just below
        }

        // Get the transformed background scaling, by using our second helper method
        AffineTransform bgTransform = getBackgroundTransform(bgImage);

        // simply draw the background
        g.drawImage(bgImage, bgTransform, null);

        // draw parallax background stars, by ssimply making use of our start class
        for (Star s : game.stars) {
            s.draw(g, game.playerShip != null ? game.playerShip.position.x : 0,
                    game.playerShip != null ? game.playerShip.position.y : 0);
        }

        // Ttile screen overlay
        if (game.showTitle) {
            g.setColor(new Color(0, 0, 0, 200)); //slighly black overlay so we can focus on text
            g.fillRect(0, 0, getWidth(), getHeight());

            // This is the main title of the game
            g.setColor(Color.CYAN);
            g.setFont(new Font("Arial", Font.BOLD, 50));
            String title = "Asteroid Mania";
            int titleWidth = g.getFontMetrics().stringWidth(title);
            g.drawString(title, getWidth() / 2 - titleWidth / 2, getHeight() / 2 - 100);

            // subtitle specifying that this is a game assignment (note that the formating is the same, just we slightly modify its position)
            g.setColor(Color.ORANGE);
            g.setFont(new Font("Arial", Font.PLAIN, 30));
            String subtitle = "Game Programming Assignment";
            int subWidth = g.getFontMetrics().stringWidth(subtitle);
            g.drawString(subtitle, getWidth() / 2 - subWidth / 2, getHeight() / 2 - 40);

            // my credentials, ID and full name
            g.setColor(Color.LIGHT_GRAY);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            String credit = "Boussoura Mohamed Nadjib - 2403343";
            g.drawString(credit, 20, getHeight() - 20);

            // pressing  I for instructions in YELLOW, extra but make sure to show everything
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            String pressI = "Press I for Instructions";
            int iWidth = g.getFontMetrics().stringWidth(pressI);
            g.drawString(pressI, getWidth() / 2 - iWidth / 2, getHeight() / 2 + 30);

            //press enter to start indicating how to start the game
            g.setColor(Color.GREEN);
            String instruction = "Press ENTER to Start";
            int instWidth = g.getFontMetrics().stringWidth(instruction);
            g.drawString(instruction, getWidth() / 2 - instWidth / 2, getHeight() - 50);

            // developper mode layout, in magenta
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            String devLabel = "Developer Mode:";
            String devStatus = game.devMode ? "ON" : "OFF";
            String devToggle = " (Press D to Toggle)";
            String devLine = devLabel + " " + devStatus + devToggle;
            int devLineWidth = g.getFontMetrics().stringWidth(devLine);
            g.setColor(Color.WHITE);
            g.drawString(devLine, getWidth() / 2 - devLineWidth / 2, getHeight() / 2 + 60);

            // small explanation about the developer mode
            g.setColor(Color.LIGHT_GRAY);
            String devExplanation = "(Dev mode gives you invincibility for testing purposes)";
            int devExpWidth = g.getFontMetrics().stringWidth(devExplanation);
            g.drawString(devExplanation, getWidth() / 2 - devExpWidth / 2, getHeight() / 2 + 80);

            // Display the highscore on the title score
            int highScore = HighScoreManager.getHighScore();
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            String hsString = "Highscore: " + highScore;
            int hsWidth = g.getFontMetrics().stringWidth(hsString);
            g.drawString(hsString, getWidth() / 2 - hsWidth / 2, getHeight() / 2 + 110);

            // Volumen switch option
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            String volumeText = "Volume: " + (int) (game.musicVolume * 100) + "% (Use +/- to adjust)";
            int volTextWidth = g.getFontMetrics().stringWidth(volumeText);
            g.drawString(volumeText, getWidth() - volTextWidth - 20, getHeight() - 20);

            // Instructions overlay:
            if (game.showInstructions) {  //if you press on I and select the instructions
                g.setColor(new Color(50, 50, 50, 220));
                g.fillRect(50, 50, getWidth() - 100, getHeight() - 100);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(3));  //this is like a frame seen in app programming (just for visual distinction)
                g.drawRect(50, 50, getWidth() - 100, getHeight() - 100);

                g.setFont(new Font("Arial", Font.PLAIN, 24));
                int yPos = 100;
                g.drawString("Controls:", 60, yPos);  //here basically, i am simply adding pixels to the int pos right after drawing them
                yPos += 40;
                g.drawString("UP Arrow  - Thrust", 60, yPos);
                yPos += 30;
                g.drawString("LEFT/RIGHT - Turn", 60, yPos);
                yPos += 30;
                g.drawString("SPACE - Shoot", 60, yPos);
                yPos += 30;
                g.drawString("P - Pause", 60, yPos);
                yPos += 30;
                yPos += 40;
                g.drawString("Press ESC to Return", 60, yPos);
            }
            return; // Skip game rendering when title screen is active.
        }

        // draw the game secene
        if (Game.doubleScoreActive) {
            g.setColor(new Color(255, 223, 0, 100));  //so when double score is active, i wanted a golder background to indicate that it is active
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        synchronized (Game.class) {
            for (GameObject obj : new ArrayList<>(game.objects))  //we simply draw the game objects
                obj.draw(g);
            for (Particle p : new ArrayList<>(game.particles))  //then the particles , Note that i am copying the array , and that is to avoid thread errors (Using an iterator would have  fixed the issue, but this is also an effecient solution)
                p.draw(g);
        }

        // draw the informations, about the lives score and level
        g.setColor(Color.YELLOW);
        g.setFont(new Font("dialog", Font.BOLD, 20));
        g.drawString("Level: " + Game.getLevel(), 20, Constants.FRAME_HEIGHT - 20);
        g.drawString("Score: " + Game.getScore(), Constants.FRAME_WIDTH / 3 + 20, Constants.FRAME_HEIGHT - 20);
        g.drawString("Lives: " + Game.getLives(), 2 * Constants.FRAME_WIDTH / 3 + 20, Constants.FRAME_HEIGHT - 20);

        // game over screen
        if (Game.getLives() == 0) {
            g.setColor(Color.YELLOW);
            g.drawString("GAME OVER Score " + Game.getScore(),
                    Constants.FRAME_WIDTH / 2 - 100, Constants.FRAME_HEIGHT / 2 - 20);

            g.setColor(Color.RED);
            g.drawString("Press ENTER to close the game",//THIS HAS BEEN ADDED when you click on enter you quit the game
                    Constants.FRAME_WIDTH / 2 - 150, Constants.FRAME_HEIGHT / 2 + 20);
        }

        //pause overlay
        if (game.paused) {  //if the flage is active
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));  //semi transparent black emoji
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 40));  //the game paused test
            g.drawString("Game Paused", getWidth() / 2 - 100, getHeight() / 2 - 50);

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press R to Resume, S to Save, L to Load, Q to Quit",
                    getWidth() / 2 - 200, getHeight() / 2);
        }

        // drawing the power up message, when taken
        if (!game.powerUpMessage.isEmpty()) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString(game.powerUpMessage, 50, 50);
        }
    }


    private AffineTransform getBackgroundTransform(Image bgImage) {
        double imWidth = bgImage.getWidth(null);
        double imHeight = bgImage.getHeight(null);
        double scaleX = (double) FRAME_WIDTH / imWidth;
        double scaleY = (double) FRAME_HEIGHT / imHeight;
        double scale = Math.max(scaleX, scaleY);

        AffineTransform transform = new AffineTransform();
        transform.scale(scale, scale);

        // Center the image if it overflows
        double newWidth = imWidth * scale;
        double newHeight = imHeight * scale;
        double offsetX = (FRAME_WIDTH - newWidth) / 2.0;
        double offsetY = (FRAME_HEIGHT - newHeight) / 2.0;
        transform.translate(offsetX, offsetY);

        return transform;
    }
    private Image getBackgroundImage() {
        if (game.showTitle) {
            return Constants.LEVEL5;
        }
        switch (Game.getLevel()) {
            case 1: return Constants.LEVEL1;
            case 2: return Constants.LEVEL2;
            case 3: return Constants.LEVEL3;
            case 4: return Constants.LEVEL4;
            case 5: return Constants.MILKYWAY1;
            default: return Constants.MILKYWAY1;
        }
    }










    public Dimension getPreferredSize(){
        return Constants.FRAME_SIZE;
    }
}
