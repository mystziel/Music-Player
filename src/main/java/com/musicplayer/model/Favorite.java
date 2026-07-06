package com.musicplayer.model;

import javax.persistence.*;

@Entity
@Table(name = "favorites")
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "music_id", unique = true, nullable = false)
    private Long musicId;

    public Favorite() {}
    public Favorite(Long musicId) { this.musicId = musicId; }
    public Long getMusicId() { return musicId; }
}