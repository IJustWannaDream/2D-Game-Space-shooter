package code;


import java.io.*;


//This simple class allows for saving, and loading a game ( stores the level, number of lives and score of the most recentrly saved game)
public class GamePersistence {
    public static void saveGameState(Game game, String filename) {
        SaveData data = new SaveData(Game.level,Game.lives,Game.score); //create a new save data file that store the lives, level and scores
        //try to open the file
        try (ObjectOutputStream out =new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(data); //write the specified data to the specified file
            System.out.println("Game state saved");  //debug
        } catch (IOException e) {
            System.err.println("Error saving game state: " +e.getMessage());  //error handling
        }
    }

    public static SaveData loadGameState(String filename) {
        //tyr to open and read the file
        try (ObjectInputStream in =new ObjectInputStream(new FileInputStream(filename))) {
            SaveData data =(SaveData) in.readObject();  //after reading it , cast it to SaveData
            System.out.println("Gamestate loaded.");
            return data;
        } catch (IOException|ClassNotFoundException e) {
            System.err.println("Error loading game state: " + e.getMessage());
            return null;
        }
    }
}
