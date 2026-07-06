package com.musicplayer.view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private PlaylistPanel playlistPanel;
    private PlayerPanel playerPanel;

    public MainFrame() {
        setTitle("AuraStream Native Desktop Premium");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(18, 18, 20));

        playlistPanel = new PlaylistPanel();
        playerPanel = new PlayerPanel();

        add(playlistPanel, BorderLayout.WEST);
        add(playerPanel, BorderLayout.CENTER);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Panel.background", new Color(18, 18, 20));
            UIManager.put("Label.foreground", Color.WHITE);
        } catch (Exception ignored) {}
    }

    public PlaylistPanel getPlaylistPanel() { return playlistPanel; }
    public PlayerPanel getPlayerPanel() { return playerPanel; }
}