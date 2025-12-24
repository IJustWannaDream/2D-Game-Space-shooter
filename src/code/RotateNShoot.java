package code;

public class RotateNShoot implements Controller {
    Action action = new Action();

    @Override
    public Action action() {
        action.shoot = true;  //always shoot
        action.turn = 1;  //and always rotate
        return action;
    }
}
