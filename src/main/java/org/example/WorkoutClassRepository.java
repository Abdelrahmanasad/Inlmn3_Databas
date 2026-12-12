package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // Hjälpmetod: Hämta en instruktör på id (behövs när vi skapar ett nytt pass)
    public Instructor findInstructorById(int id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Instructor.class, id);
        } finally {
            em.close();
        }
    }


    public WorkoutClass create(WorkoutClass wc) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(wc);
            em.getTransaction().commit();
            return wc;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }


    public WorkoutClass findById(int id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(WorkoutClass.class, id);
        } finally {
            em.close();
        }
    }


    public List<WorkoutClass> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT w FROM WorkoutClass w ORDER BY w.id", WorkoutClass.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }


    public WorkoutClass update(int id, int newMaxSpots) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            WorkoutClass wc = em.find(WorkoutClass.class, id);
            if (wc != null) {
                wc.setMaxSpots(newMaxSpots);
            }
            em.getTransaction().commit();
            return wc;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }


    public boolean delete(int id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            WorkoutClass wc = em.find(WorkoutClass.class, id);
            if (wc != null) {
                em.remove(wc);
                em.getTransaction().commit();
                return true;
            }
            em.getTransaction().commit();
            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }


    public List<WorkoutClass> findByWeekday(String weekday) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "select w from WorkoutClass w where w.weekday = :weekday order by w.startTime",
                            WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}