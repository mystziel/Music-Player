package com.musicplayer.view;

import com.musicplayer.model.Music;
import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;

public class PlayerPanel extends JPanel {
    private CDSpinnerLabel cdSpinner;
    private JTextPane lyricsArea;
    private JScrollPane lyricsScroll;
    private JPanel rightPanel;
    private JPanel sliderRow;
    private JLabel trackTitle, trackMeta, infoPane, timeStringLabel;
    private JButton togglePlayPauseBtn, nextBtn, prevBtn, favBtn, loopBtn, lyricsToggleBtn;
    private JSlider progressSlider;

    public PlayerPanel() {
        setBackground(new Color(24, 24, 27));
        setLayout(new BorderLayout(20, 0));

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.BOTH;

        cdSpinner = new CDSpinnerLabel();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; gbc.weighty = 0.45;
        leftPanel.add(cdSpinner, gbc);

        JPanel textStack = new JPanel(new GridLayout(3, 1, 2, 2));
        textStack.setOpaque(false);
        Dimension lockedTextDimension = new Dimension(320, 85);
        textStack.setPreferredSize(lockedTextDimension);
        textStack.setMinimumSize(lockedTextDimension);
        textStack.setMaximumSize(lockedTextDimension);

        trackTitle = new JLabel("", SwingConstants.CENTER);
        trackTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        trackTitle.setForeground(Color.WHITE);

        trackMeta = new JLabel("", SwingConstants.CENTER);
        trackMeta.setFont(new Font("SansSerif", Font.PLAIN, 13));
        trackMeta.setForeground(new Color(180, 180, 190));

        infoPane = new JLabel("", SwingConstants.CENTER);
        infoPane.setFont(new Font("SansSerif", Font.ITALIC, 11));
        infoPane.setForeground(new Color(139, 92, 246));

        textStack.add(trackTitle);
        textStack.add(trackMeta);
        textStack.add(infoPane);

        gbc.gridy = 1; gbc.weighty = 0.15; gbc.fill = GridBagConstraints.HORIZONTAL;
        leftPanel.add(textStack, gbc);

        progressSlider = new JSlider(0, 100, 0);
        progressSlider.setBackground(new Color(24, 24, 27));
        progressSlider.setForeground(new Color(139, 92, 246));

        progressSlider.setUI(new TimelineSliderUI(progressSlider));

        timeStringLabel = new JLabel("00:00 / 00:00", SwingConstants.RIGHT);
        timeStringLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        timeStringLabel.setForeground(Color.GRAY);

        sliderRow = new JPanel(new BorderLayout(5, 2));
        sliderRow.setOpaque(false);
        sliderRow.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        sliderRow.add(progressSlider, BorderLayout.CENTER);
        sliderRow.add(timeStringLabel, BorderLayout.SOUTH);

        gbc.gridy = 2; gbc.weighty = 0.08; gbc.fill = GridBagConstraints.HORIZONTAL;
        leftPanel.add(sliderRow, gbc);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        controls.setOpaque(false);

        prevBtn = new JButton("⏮");
        togglePlayPauseBtn = new JButton("▶");
        nextBtn = new JButton("⏭");
        loopBtn = new JButton("🔁");
        favBtn = new JButton("♡");
        lyricsToggleBtn = new JButton("👁");

        JButton[] displayCollection = new JButton[]{prevBtn, togglePlayPauseBtn, nextBtn, loopBtn, favBtn, lyricsToggleBtn};
        for (JButton b : displayCollection) {
            b.setFont(new Font("SansSerif", Font.PLAIN, 20));
            b.setForeground(Color.WHITE);
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            controls.add(b);
        }
        lyricsToggleBtn.setForeground(Color.GRAY);

        gbc.gridy = 3; gbc.weighty = 0.07; gbc.fill = GridBagConstraints.BOTH;
        leftPanel.add(controls, gbc);

        rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(18, 18, 20));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        rightPanel.setPreferredSize(new Dimension(350, 0));

        JLabel lyricalHeader = new JLabel("Lyrics");
        lyricalHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        lyricalHeader.setForeground(Color.WHITE);
        lyricalHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        rightPanel.add(lyricalHeader, BorderLayout.NORTH);

        lyricsArea = new JTextPane();
        lyricsArea.setEditable(false);
        lyricsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lyricsArea.setBackground(new Color(18, 18, 20));
        lyricsArea.setForeground(new Color(140, 140, 150));

        lyricsArea.setText("\n\n\n\n\nPick a song");
        SimpleAttributeSet centerStyle = new SimpleAttributeSet();
        StyleConstants.setAlignment(centerStyle, StyleConstants.ALIGN_CENTER);
        lyricsArea.getStyledDocument().setParagraphAttributes(0, lyricsArea.getText().length(), centerStyle, false);

        lyricsScroll = new JScrollPane(lyricsArea);
        lyricsScroll.setBorder(BorderFactory.createEmptyBorder());
        lyricsScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        rightPanel.add(lyricsScroll, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        setLyricsPanelVisible(false);
        setTrackerVisible(false);
    }

    public void updateActiveDisplay(Music m, String lyricsText, boolean isFav) {
        trackTitle.setText(m.getTitle());
        trackMeta.setText(m.getArtist());
        infoPane.setText("Genre: " + m.getGenre() + " | Year: " + m.getYear());

        lyricsArea.setText(lyricsText);
        lyricsArea.setForeground(new Color(210, 210, 220));
        SimpleAttributeSet leftStyle = new SimpleAttributeSet();
        StyleConstants.setAlignment(leftStyle, StyleConstants.ALIGN_LEFT);
        lyricsArea.getStyledDocument().setParagraphAttributes(0, lyricsText.length(), leftStyle, false);

        SwingUtilities.invokeLater(() -> {
            lyricsArea.setCaretPosition(0);
            if (lyricsScroll != null && lyricsScroll.getVerticalScrollBar() != null) {
                lyricsScroll.getVerticalScrollBar().setValue(0);
            }
        });

        setFavButtonUI(isFav);
        cdSpinner.loadCDImage(m.getImagePath());
        setPlayingUIState(true);
    }

    public void setPlayingUIState(boolean isPlaying) {
        togglePlayPauseBtn.setText(isPlaying ? "⏸" : "▶");
        togglePlayPauseBtn.setForeground(isPlaying ? new Color(59, 130, 246) : new Color(34, 197, 94));
        cdSpinner.setSpinning(isPlaying);
    }

    public void setFavButtonUI(boolean isFav) {
        favBtn.setText(isFav ? "♥" : "♡");
        favBtn.setForeground(isFav ? new Color(244, 63, 94) : Color.WHITE);
    }

    public void setLoopButtonUI(boolean isLoop) {
        loopBtn.setForeground(isLoop ? new Color(139, 92, 246) : Color.WHITE);
    }

    public void setLyricsPanelVisible(boolean visible) {
        rightPanel.setVisible(visible);
        lyricsToggleBtn.setForeground(visible ? new Color(139, 92, 246) : Color.GRAY);
    }

    public void setTrackerVisible(boolean visible) {
        sliderRow.setVisible(visible);
    }

    public JLabel getTimeStringLabel() { return timeStringLabel; }
    public CDSpinnerLabel getCdSpinner() { return cdSpinner; }
    public JSlider getProgressSlider() { return progressSlider; }

    public void addTogglePlayPauseListener(ActionListener l) { togglePlayPauseBtn.addActionListener(l); }
    public void addNextListener(ActionListener l) { nextBtn.addActionListener(l); }
    public void addPrevListener(ActionListener l) { prevBtn.addActionListener(l); }
    public void addFavListener(ActionListener l) { favBtn.addActionListener(l); }
    public void addLoopListener(ActionListener l) { loopBtn.addActionListener(l); }
    public void addLyricsToggleListener(ActionListener l) { lyricsToggleBtn.addActionListener(l); }

    private static class TimelineSliderUI extends BasicSliderUI {
        public TimelineSliderUI(JSlider b) {
            super(b);
        }

        @Override
        protected void calculateGeometry() {
            super.calculateGeometry();
            trackRect.x = 15;
            trackRect.width = slider.getWidth() - 30;
        }

        @Override
        protected TrackListener createTrackListener(JSlider slider) {
            return new TrackListener() {
                @Override
                public void mousePressed(MouseEvent e) {
                    slider.setValue(valueForXPosition(e.getX()));
                    super.mousePressed(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    slider.setValue(valueForXPosition(e.getX()));
                    super.mouseDragged(e);
                }
            };
        }
    }

    public static class CDSpinnerLabel extends JComponent {
        private Image discArtwork;
        private double rotationAngle = 0.0;
        private Timer rotationTimer;
        private boolean activeSpin = false;

        public CDSpinnerLabel() {
            setPreferredSize(new Dimension(220, 220));
            rotationTimer = new Timer(30, e -> {
                if (!activeSpin) return;
                rotationAngle += 0.04;
                if (rotationAngle >= Math.PI * 2) rotationAngle = 0;
                repaint();
            });
            rotationTimer.start();
        }

        public void loadCDImage(String path) {
            try {
                discArtwork = new ImageIcon(path).getImage();
            } catch (Exception e) {
                discArtwork = null;
            }
            repaint();
        }

        public void setSpinning(boolean spin) { this.activeSpin = spin; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int diameter = Math.min(getWidth(), getHeight()) - 20;
            int radius = diameter / 2;

            g2.translate(cx, cy);
            g2.rotate(rotationAngle);

            Shape discOuter = new Ellipse2D.Double(-radius, -radius, diameter, diameter);
            g2.setClip(discOuter);

            if (discArtwork != null) {
                g2.drawImage(discArtwork, -radius, -radius, diameter, diameter, this);
            } else {
                g2.setColor(new Color(35, 35, 40));
                g2.fill(discOuter);
                g2.setColor(Color.DARK_GRAY);
                g2.setStroke(new BasicStroke(2.0f));
                for (int r = 20; r < radius; r += 15) {
                    g2.draw(new Ellipse2D.Double(-r, -r, r * 2, r * 2));
                }
            }

            g2.setClip(null);
            g2.setColor(new Color(24, 24, 27));
            int centerHoleDiameter = 36;
            g2.fill(new Ellipse2D.Double(-centerHoleDiameter / 2, -centerHoleDiameter / 2, centerHoleDiameter, centerHoleDiameter));
            g2.setColor(Color.DARK_GRAY);
            g2.draw(new Ellipse2D.Double(-centerHoleDiameter / 2, -centerHoleDiameter / 2, centerHoleDiameter, centerHoleDiameter));
            g2.dispose();
        }
    }
}