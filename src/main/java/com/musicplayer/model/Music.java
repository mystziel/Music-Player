package com.musicplayer.model;

import javax.persistence.*;

@Entity
@Table(name = "music_library")
public class Music {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String artist;

    @Column(name = "release_year")
    private int year;

    @Column(nullable = false)
    private String genre;

    @Column(name = "audio_path", nullable = false)
    private String audioPath;

    @Column(name = "image_path")
    private String imagePath;

    @Column(name = "lyrics_path")
    private String lyricsPath;

    public Music() {}

    public Music(String title, String artist, int year, String genre, String audioPath, String imagePath, String lyricsPath) {
        this.title = title;
        this.artist = artist;
        this.year = year;
        this.genre = genre;
        this.audioPath = audioPath;
        this.imagePath = imagePath;
        this.lyricsPath = lyricsPath;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getYear() { return year; }
    public String getGenre() { return genre; }
    public String getAudioPath() { return audioPath; }
    public String getImagePath() { return imagePath; }
    public String getLyricsPath() { return lyricsPath; }

    @Override
    public String toString() {
        return title + " - " + artist;
    }
}