package code;

import utilities.ImageManager;

import java.awt.image.BufferedImage;
import java.io.IOException;

public class FlameAnimation {
    // same explanation as ExplosionAnimation Class
    private static final int FRAME_COLS = 8;  // number of columns in flame.png
    private static final int FRAME_ROWS = 4;  //number of rows in flame.png
    private static final int NUM_FRAMES = FRAME_COLS * FRAME_ROWS;

    //the array holding each frame
    private BufferedImage[] frames;
    private int currentFrame;

    //controls how fast the animation moves (smaller = faster cycle)
    private double animationSpeed = 0.35;  //I tweaked this value so that the animation is very visiblle
    private int frameCounter = 0;

    public FlameAnimation() {
        try {
            //load the entire sprite sheet
            BufferedImage sheet = (BufferedImage) ImageManager.loadImage("flame");

            //slice the sheet into frames
            frames =new BufferedImage[NUM_FRAMES];
            int frameWidth  =sheet.getWidth() / FRAME_COLS;
            int frameHeight= sheet.getHeight()/ FRAME_ROWS;

            int index= 0;
            //same logic used in explosion animation
            for (int row =0; row < FRAME_ROWS; row++) {
                for (int col = 0; col < FRAME_COLS; col++) {
                    frames[index++] =sheet.getSubimage(
                            col* frameWidth,
                            row *frameHeight,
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
        // Count frames : advance animation when it hits 'animationSpeed'
        frameCounter++;
        if (frameCounter >= animationSpeed) {
            frameCounter = 0;
            currentFrame = (currentFrame + 1) % NUM_FRAMES;
        }
    }

    public BufferedImage getCurrentFrame() {
        return frames[currentFrame];
    }

    //used for debuggin during testing
    public BufferedImage getFrame(int index) {
        return frames[index];
    }
    public int getNumFrames() {
        return frames.length;
    }

}
