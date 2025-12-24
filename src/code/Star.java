package code;

import java.awt.*;
import java.awt.geom.Ellipse2D;

public class Star {
    public double x, y, z;

    public Star(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    // draw the start where z is the distance from the screen
    public void draw(Graphics2D g, double cameraX, double cameraY) {
        // Calculate the on-screen position, factoring in the parallax effect (adding depth by scaling objects, making distant objects "closer")
        int drawX = (int)(x - cameraX / z);
        int drawY = (int)(y - cameraY / z);

        // Closer stars are brighter and larger
        int size = (int)Math.max(2, 8 - z);  // z is randlmly generated

        // Brightness: closer stars brighter, farther stars dimmer
        float brightness = (float)Math.min(1.0, 1.0 - (z - 1) / 5.0); //say that z is really colse to the screen (small, z=1) then (z-1)=1/5 = 0...., so the second parameter is equal to 1 ,and min 1,1 is 1, so the start is really bright since very close

        // Set the star color directly based on brightness.
        Color starColor = new Color(brightness, brightness, brightness);

        // Draw a simple filled circle for the star.
        g.setColor(starColor);
        g.fillOval(drawX, drawY, size, size);
    }
}
