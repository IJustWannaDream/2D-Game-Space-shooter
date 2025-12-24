package code;

import java.io.*;

public class HighScoreManager {
    private static final String HIGH_SCORE_FILE = "highscore.dat";  //this is simply the name of the file that stores the highscore

    // reads the highscore from the file : returns 0 if file not found or error occurs
    public static int getHighScore() {
        int highScore =0;
        //tries to read the high score
        try (BufferedReader br =new BufferedReader(new FileReader(HIGH_SCORE_FILE))){
            String line =br.readLine();  //read the first line
            if (line!= null) {
                highScore =Integer.parseInt(line);  //then convert it to an integer
            }
        } catch (IOException|NumberFormatException e) {
            // file may not exist (which is fine)
            System.out.println("No highscore file found, starting with 0.");
        }
        return highScore;
    }

    // saves the highscore to file
    public static void saveHighScore(int score) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(HIGH_SCORE_FILE))) {  //tries to open the file in write mode
            pw.println(score);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
