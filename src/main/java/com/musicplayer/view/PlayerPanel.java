package com.musicplayer.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class PlayerPanel extends JPanel {
    private JLabel albumArtLabel;
    private JTextArea lyricsArea;
    private JSlider progressSlider;
    private JButton playBtn, pauseBtn, stopBtn;

    public PlayerPanel() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.BOTH;

        albumArtLabel = new JLabel("Select a Song to Begin", SwingConstants.CENTER);
        albumArtLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        albumArtLabel.setPreferredSize(new Dimension(220, 220));
        albumArtLabel.setOpaque(true);
        albumArtLabel.setBackground(Color.DARK_GRAY);
        albumArtLabel.setForeground(Color.WHITE);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.4; gbc.weighty = 0.7;
        add(albumArtLabel, gbc);

        lyricsArea = new JTextArea("Lyrics will track here dynamically...");
        lyricsArea.setEditable(false);
        lyricsArea.setLineWrap(true);
        lyricsArea.setWrapStyleWord(true);
        lyricsArea.setFont(new Font("Serif", Font.ITALIC, 16));
        lyricsArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane lyricsScroll = new JScrollPane(lyricsArea);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.6; gbc.weighty = 0.7;
        add(lyricsScroll, gbc);

        progressSlider = new JSlider(0, 100, 0);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.weighty = 0.1;
        add(progressSlider, gbc);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 5));
        playBtn = new JButton("Play ▶");
        pauseBtn = new JButton("Pause ⏸");
        stopBtn = new JButton("Stop ⏹");
        
        Dimension btnSize = new Dimension(100, 35);
        playBtn.setPreferredSize(btnSize);
        pauseBtn.setPreferredSize(btnSize);
        stopBtn.setPreferredSize(btnSize);

        controls.add(playBtn);
        controls.add(pauseBtn);
        controls.add(stopBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.weighty = 0.2;
        add(controls, gbc);
    }

    public void updateDisplay(String lyricText, String imgPath) {
        lyricsArea.setText(lyricText);
        try {
            ImageIcon icon = new ImageIcon(imgPath);
            Image img = icon.getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH);
            albumArtLabel.setIcon(new ImageIcon(img));
            albumArtLabel.setText("");
        } catch (Exception e) {
            albumArtLabel.setIcon(null);
            albumArtLabel.setText("Missing Album Art Asset");
        }
    }

    public void setPlayAction(ActionListener l) { playBtn.addActionListener(l); }
    public void setPauseAction(ActionListener l) { pauseBtn.addActionListener(l); }
    public void setStopAction(ActionListener l) { stopBtn.addActionListener(l); }
    
    public void addPlayButtonListener(java.awt.event.ActionListener listener) {
    playBtn.addActionListener(listener);
}

    public void addPauseButtonListener(java.awt.event.ActionListener listener) {
        pauseBtn.addActionListener(listener);
    }

    public void addStopButtonListener(java.awt.event.ActionListener listener) {
        stopBtn.addActionListener(listener);
    }

}
