package com.musicplayer.view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private PlaylistPanel playlistPanel;
    private PlayerPanel playerPanel;

    public MainFrame() {
        setTitle("AuraStream Native Desktop Media Framework");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout(15, 15)); 

        playlistPanel = new PlaylistPanel();
        playerPanel = new PlayerPanel();

        add(playlistPanel, BorderLayout.WEST);   
        add(playerPanel, BorderLayout.CENTER);   

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception ignored) {}
    }

    public PlaylistPanel getPlaylistPanel() { return playlistPanel; }
    public PlayerPanel getPlayerPanel() { return playerPanel; }
}
