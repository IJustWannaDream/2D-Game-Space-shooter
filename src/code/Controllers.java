package code;

import utilities.Vector2D;

import static code.Constants.DT;
import static code.Constants.FRAME_WIDTH;


public class Controllers {
    public static GameObject findTarget(Ship ship, Iterable<GameObject> gameObjects, double distanceLimit) {
        // don't find targets further away than distanceLimit
        double minDistance = FRAME_WIDTH;
        GameObject closestTarget = null;

        for (GameObject obj : gameObjects) {
            if (obj==ship || !ship.canHit(obj) || (obj instanceof Bullet)) //handles exepctions to skip (friendly ships, nullets...)
                continue;
            double dist = ship.distance(obj);
            if (dist < distanceLimit && dist < minDistance) {  // will shoot the closes target found
                closestTarget = obj;
                minDistance = dist;
            }
        }
        // if (closestTarget==null) System.out.println("No target found");
        return closestTarget;
    }

    public static double angleToTarget(Ship ship, GameObject target) {
        Vector2D targetPosition = new Vector2D(target.position).addScaled(target.velocity, Constants.DT * 5); //predicts target's future position by factoring the valocity with a small amount of time
        return ship.direction.angle(targetPosition.subtract(ship.position)); //return the calculated angle between the ships direction, and the target's predicted position
    }

    public static int aim(Ship ship, GameObject target) {
        double angle = angleToTarget(ship, target);  //we get the angle of aim
        //System.out.println("angle = " + angle);
        if (Math.abs(angle) < 0.8 * Ship.STEER_RATE * DT)  //if the angle is within range, no turn required
            return 0;
        else
            return angle > 0 ? 1 : -1;  //turn either left or right if its the case
    }

}
