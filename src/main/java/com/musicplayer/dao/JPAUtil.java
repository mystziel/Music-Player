package com.musicplayer.dao;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class JPAUtil {
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("MusicPlayerPU");

    public static EntityManagerFactory getEntityManagerFactory() { return emf; }
    public static void shutdown() {
        if (emf != null && emf.isOpen()) emf.close();
    }
}