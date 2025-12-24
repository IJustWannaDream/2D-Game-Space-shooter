package code;
import java.io.Serializable;

public class SaveData implements Serializable { //Serilizable transform data into bytes, then deconstruc it for later usage, allowing saves
    private static final long serialVersionUID = 1L;

    public int level;  //in our case, these are the date we want to remember about
    public int lives;
    public int score;

    public SaveData(int level, int lives, int score) {
        this.level =level;
        this.lives = lives;
        this.score =score;
    }
}
