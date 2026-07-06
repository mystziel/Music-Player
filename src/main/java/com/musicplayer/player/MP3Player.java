package com.musicplayer.player;

import javazoom.jl.player.Player;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Header;
import java.io.BufferedInputStream;
import java.io.FileInputStream;

public class MP3Player {
    private Player player;
    private Thread playbackThread;
    private String currentFilePath;
    private boolean isPaused;

    private int accumulatedTimeMs = 0;
    private int totalDurationSeconds = 0;
    private long pauseLocationBytes;
    private FileInputStream fis;

    public synchronized void play(String filePath) {
        try {
            if (currentFilePath != null && currentFilePath.equals(filePath) && isPaused) {
                isPaused = false;
                fis = new FileInputStream(filePath);
                fis.skip(fis.available() - pauseLocationBytes);
                executePlayback(fis);
                return;
            }

            stop();
            currentFilePath = filePath;
            isPaused = false;
            totalDurationSeconds = scanExactDurationSeconds(filePath);

            fis = new FileInputStream(filePath);
            executePlayback(fis);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void executePlayback(FileInputStream input) {
        playbackThread = new Thread(() -> {
            try {
                BufferedInputStream bis = new BufferedInputStream(input);
                player = new Player(bis);
                player.play();
            } catch (Exception e) {
                System.out.println("Audio track stream ended or paused cleanly.");
            }
        });
        playbackThread.start();
    }

    public synchronized void pause() {
        if (player != null && !isPaused) {
            try {
                isPaused = true;
                accumulatedTimeMs += player.getPosition();
                pauseLocationBytes = fis.available();
                player.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized void stop() {
        if (player != null) {
            player.close();
            player = null;
        }
        if (playbackThread != null) {
            playbackThread.interrupt();
            playbackThread = null;
        }
        isPaused = false;
        currentFilePath = null;
        pauseLocationBytes = 0;
        accumulatedTimeMs = 0;
        totalDurationSeconds = 0;
    }

    public synchronized void seek(int percent) {
        if (currentFilePath == null) return;
        try {
            boolean wasPlaying = (player != null && !isPaused);
            if (player != null) player.close();
            if (playbackThread != null) playbackThread.interrupt();

            fis = new FileInputStream(currentFilePath);
            long totalBytes = fis.available();
            long skipBytes = (long) ((percent / 100.0) * totalBytes);
            fis.skip(skipBytes);

            pauseLocationBytes = totalBytes - skipBytes;
            accumulatedTimeMs = (int) ((percent / 100.0) * totalDurationSeconds * 1000);

            if (wasPlaying) {
                isPaused = false;
                executePlayback(fis);
            } else {
                isPaused = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public synchronized boolean isPlaying() {
        return player != null && !isPaused;
    }

    public synchronized int getCurrentTimeSeconds() {
        if (currentFilePath == null) return 0;
        int currentMs = accumulatedTimeMs;
        if (player != null && !isPaused) {
            currentMs += player.getPosition();
        }
        int currentSec = currentMs / 1000;
        if (currentSec > totalDurationSeconds) currentSec = totalDurationSeconds;
        return currentSec;
    }

    public synchronized int getTotalDurationSeconds() {
        return totalDurationSeconds;
    }

    public synchronized int getProgressPercentage() {
        if (totalDurationSeconds <= 0) return 0;
        return (getCurrentTimeSeconds() * 100) / totalDurationSeconds;
    }

    private int scanExactDurationSeconds(String filePath) {
        long totalMs = 0;
        try (FileInputStream scanFis = new FileInputStream(filePath)) {
            Bitstream bitstream = new Bitstream(scanFis);
            Header header;
            while ((header = bitstream.readFrame()) != null) {
                totalMs += header.ms_per_frame();
                bitstream.closeFrame();
            }
            bitstream.close();
        } catch (Exception e) {
            return 180;
        }
        return (int) (totalMs / 1000);
    }
}