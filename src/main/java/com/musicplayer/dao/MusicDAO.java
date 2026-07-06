package com.musicplayer.dao;

import com.musicplayer.model.Music;
import javax.persistence.EntityManager;
import java.util.List;

public class MusicDAO {
    public List<Music> getAllMusic() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT m FROM Music m", Music.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void saveMusic(Music music) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(music);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}