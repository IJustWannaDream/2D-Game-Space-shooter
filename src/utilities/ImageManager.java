package utilities;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ImageManager {
    public final static String path = "images/";
    public final static String ext = ".png";  //the used images are pngs

    public static Map<String, Image> images = new HashMap<String, Image>();  //each image is associated with a string

    public static Image getImage(String s) {
        return images.get(s);
    }  ///help to retrieve an image

    public static Image loadImage(String fname) throws IOException {  //
        BufferedImage img = null; //read image from file
        img = ImageIO.read(new File(path + fname + ext));
        images.put(fname, img); //store the image for reuse
        System.out.println("loaded image");  //debugging
        return img;
    }

    public static Image loadImage(String imName, String fname) throws IOException {
        BufferedImage img = null;
        img = ImageIO.read(new File(path + fname + ext));
        images.put(imName, img); //this one allows you to store it in a hash map, using a custom key to retrieve it
        return img;
    }

    public static void loadImages(String[] fNames) throws IOException {
        for (String s : fNames)
            loadImage(s); //load each image
    }

    //load mutliple images from an iterable collection of file names
    public static void loadImages(Iterable<String> fNames) throws IOException {
        for (String s : fNames)
            loadImage(s);
    }

}
