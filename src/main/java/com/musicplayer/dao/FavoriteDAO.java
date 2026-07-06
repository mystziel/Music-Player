package com.musicplayer.dao;

import com.musicplayer.model.Favorite;
import javax.persistence.EntityManager;
import java.util.List;
import java.util.stream.Collectors;

public class FavoriteDAO {

    public List<Long> getFavoriteIds() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            List<Favorite> list = em.createQuery("SELECT f FROM Favorite f", Favorite.class).getResultList();
            return list.stream().map(Favorite::getMusicId).collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

    public void toggleFavorite(Long musicId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            List<Favorite> existing = em.createQuery("SELECT f FROM Favorite f WHERE f.musicId = :mid", Favorite.class)
                    .setParameter("mid", musicId)
                    .getResultList();

            if (!existing.isEmpty()) {
                em.remove(em.contains(existing.get(0)) ? existing.get(0) : em.merge(existing.get(0)));
            } else {
                em.persist(new Favorite(musicId));
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}