package com.musicplayer;

import com.musicplayer.view.MainFrame;
import javax.swing.SwingUtilities;
import java.util.Arrays;

public class MusicPlayer {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame appWindow = new MainFrame();
            
            // 1. Load mock song information
            appWindow.getPlaylistPanel().updateList(Arrays.asList(
                "Bohemian Rhapsody - Queen",
                "Hotel California - Eagles",
                "Beat It - Michael Jackson",
                "Stayin' Alive - Bee Gees",
                "Blue Monday - New Order"
            ));
            
            // 2. Track when a user clicks a song from the library list
            appWindow.getPlaylistPanel().addSongListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) { 
                    String selectedSong = appWindow.getPlaylistPanel().getSongJList().getSelectedValue();
                    System.out.println("UI Event: Selected -> " + selectedSong);
                    
                    // Instantly update layout content text view
                    appWindow.getPlayerPanel().updateDisplay(
                        "Currently Loading Lyrics for:\n" + selectedSong + "\n\n[Track metadata linked successfully]", 
                        "assets/placeholder.jpg"
                    );
                }
            });

            // 3. Connect Media transport buttons to test logs
            appWindow.getPlayerPanel().addPlayButtonListener(e -> {
                System.out.println("UI Event: Play button clicked! (Spawning Audio Engine Thread)");
            });

            appWindow.getPlayerPanel().addPauseButtonListener(e -> {
                System.out.println("UI Event: Pause button clicked! (Suspending audio input stream)");
            });

            appWindow.getPlayerPanel().addStopButtonListener(e -> {
                System.out.println("UI Event: Stop button clicked! (Resetting stream position marker)");
            });
            
            appWindow.setVisible(true);
        });
    }
}
