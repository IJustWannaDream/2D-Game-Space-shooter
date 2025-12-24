package code;

import utilities.ImageManager;

import java.awt.image.BufferedImage;
import java.io.IOException;

public class ExplosionAnimation {
    // if you check our image of explosion animation, you will see that the animation is set in frames (6 rows and 6 columns) from left to right
    private static final int FRAME_COLS = 6;
    private static final int FRAME_ROWS = 6;
    private static final int NUM_FRAMES = FRAME_COLS * FRAME_ROWS;

    private BufferedImage[] frames;  //to store all the frames
    private int currentFrame;
    private int frameCounter;  //to keep track of their number

    // How many update cycles per frame
    private double animationSpeed = 0.35;

    // Once the animation reaches the last frame, we mark it done
    private boolean done = false;

    public ExplosionAnimation() {
        try {
            // Load the explosion sprite sheet from our images folder
            BufferedImage sheet = (BufferedImage) ImageManager.loadImage("explosion");
            frames = new BufferedImage[NUM_FRAMES]; //initilize the array to the correct size

            int frameWidth  = sheet.getWidth()  / FRAME_COLS; //this is how we determine the size of each column and row (height and width )
            int frameHeight = sheet.getHeight() / FRAME_ROWS; //note that the image is a square, so easy to calculate

            int index = 0;
            for (int row = 0; row < FRAME_ROWS; row++) {
                for (int col = 0; col < FRAME_COLS; col++) {

                    //SubImage method is part of the JAVA 2d API , where it takes the x and y cooridnates of the sub image and its dimension (calculate previously)
                    //to return an image containing only the portion
                    //So the array will hold images of EACH frame in the animation sheet
                    frames[index++] = sheet.getSubimage(
                            col * frameWidth,
                            row * frameHeight,
                            frameWidth,
                            frameHeight
                    );
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void update() {
        // If we're already done, skip
        if (done) return;

        frameCounter++;
        if (frameCounter >= animationSpeed) {
            frameCounter = 0; //this ensure that we loop through the animation
            currentFrame++;
            // If we've reached the last frame, mark done
            if (currentFrame >= NUM_FRAMES) {
                currentFrame = NUM_FRAMES - 1; // stay on last frame
                done = true;
            }
        }
    }

    public BufferedImage getCurrentFrame() {
        return frames[currentFrame];
    }

    public boolean isDone() {
        return done;
    }
}
