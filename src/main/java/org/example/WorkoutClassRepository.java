package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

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

    public List<Member> findAllMembers() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "select distinct m from Member m left join fetch m.workoutClasses order by m.id",
                            Member.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Member findMemberWithClassesById(int memberId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "select m from Member m left join fetch m.workoutClasses where m.id = :id",
                            Member.class)
                    .setParameter("id", memberId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public void bookMemberToClass(int memberId, int workoutClassId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Member member = em.find(Member.class, memberId);
            WorkoutClass workoutClass = em.find(WorkoutClass.class, workoutClassId);
            if (member != null && workoutClass != null) {
                member.bookWorkoutClass(workoutClass);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}