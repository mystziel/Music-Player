package com.musicplayer;

import com.musicplayer.controller.MusicController;
import com.musicplayer.view.MainFrame;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame appWindow = new MainFrame();
            new MusicController(appWindow);
            appWindow.setVisible(true);
        });
    }
}