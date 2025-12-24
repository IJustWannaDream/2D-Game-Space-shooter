package code;

import utilities.SoundManager;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Keys extends KeyAdapter implements Controller {
    Action action;
    private Game game;  // Reference to the game instance

    // Constructor now takes a Game object
    public Keys(Game game) {
        action = new Action();
        this.game = game;
    }

    @Override
    public Action action() {
        return action;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        //Game over handling:
        if (Game.gameOver) {
            if (key == KeyEvent.VK_ENTER) {  //when presses enter it closes the game
                System.exit(0);
            }
            return;
        }

        // Title screen handling
        if (game.showTitle) {
            // if we are showing the instructions, only ESCP can close it
            if (game.showInstructions) {
                if (key == KeyEvent.VK_ESCAPE) {
                    game.showInstructions = false;  //close it if escp has been pressed
                }
                return;
            }

            // Adjustement of the volume
            if (key == KeyEvent.VK_PLUS || key == KeyEvent.VK_ADD || key == KeyEvent.VK_EQUALS) { // we simply add or substract based on + or - buttons
                game.musicVolume = Math.min(1.0f, game.musicVolume + 0.1f); // we use the min to ensure that the max is 100%, and only add by ten percent
                //The volume we are modifying is the music
                SoundManager.setVolume(game.titleMusicClip, game.musicVolume);
                System.out.println("Volume increased to " + (int)(game.musicVolume * 100) + "%");
                return;
            } else if (key == KeyEvent.VK_MINUS || key == KeyEvent.VK_SUBTRACT) {
                game.musicVolume = Math.max(0.0f, game.musicVolume - 0.1f);  //same logic for substract, however, we cannot go below 0%
                SoundManager.setVolume(game.titleMusicClip, game.musicVolume);
                System.out.println("Volume decreased to " + (int)(game.musicVolume * 100) + "%");
                return;
            }

            // Process title screen keys
            switch (key) {
                case KeyEvent.VK_ENTER:
                    // Start the game by pressing enter
                    game.showTitle = false;
                    break;
                case KeyEvent.VK_I:
                    // Show instructions overlay by PRESSING I
                    game.showInstructions = true;
                    break;
                case KeyEvent.VK_D:
                    // Toggle Developer Mode by pressing  D
                    game.devMode = !game.devMode;
                    System.out.println("Developer Mode: " + (game.devMode ? "ON" : "OFF"));
                    break;
                default:
                    break;
            }
            return;
        }

        // Pause menu
        if (game.paused) {
            switch (key) {
                case KeyEvent.VK_R:  // Press R to resume
                    game.paused = false;
                    game.pauseMessage = "";
                    break;
                case KeyEvent.VK_S:  // S to Save
                    GamePersistence.saveGameState(game, "savegame.dat");
                    game.pauseMessage = "Game Saved! Press R to Resume.";  //with proper message for a successful save
                    break;
                case KeyEvent.VK_L:  // L for Load
                    SaveData data = GamePersistence.loadGameState("savegame.dat");
                    if (data != null) {
                        Game.level = data.level;
                        Game.lives = data.lives;
                        Game.score = data.score;
                        game.newLife();
                        if (Game.level > 1) {  //the reason why we add life, is because load need to kill the player before regenerating the level
                            Game.addLife();
                        }
                        game.pauseMessage = "Game Loaded! Press R to Resume.";
                    }
                    break;
                case KeyEvent.VK_Q:  // Q to Quit
                    System.exit(0);
                    break;
                default:
                    break;
            }
            return;
        }

        // Normal commands (the game itself
        if (key == KeyEvent.VK_P) {  // Toggle pause by pressing P
            game.paused = !game.paused;
        }
        switch (key) {
            case KeyEvent.VK_UP:
                action.thrust = 1;
                break;
            case KeyEvent.VK_LEFT:
                action.turn = -1;
                break;
            case KeyEvent.VK_RIGHT:
                action.turn = 1;
                break;
            case KeyEvent.VK_SPACE:
                action.shoot = true;
                break;
        }
    }


    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        switch (key) {
            case KeyEvent.VK_UP:
                action.thrust = 0;
                SoundManager.stopThrust(); // ADDED sound when stopping the thrust
                break;
            case KeyEvent.VK_LEFT:
                action.turn = 0;
                break;
            case KeyEvent.VK_RIGHT:
                action.turn = 0;
                break;
            case KeyEvent.VK_SPACE:
                action.shoot = false;
                break;
        }
    }
}
