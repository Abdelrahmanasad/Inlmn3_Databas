# Inlämning 3: JPA-CRUD (`gymdb`)

Java Maven project using **Hibernate 7**, **Jakarta Persistence (JPA)**, **HikariCP**, and **MySQL** to manage gym instructors, workout classes, members, and bookings.

## Setup & Running
1. Execute `sql/create.sql` in MySQL to create and populate `gymdb`.
2. Set the environment variable `DB_PASSWORD` to your MySQL root password in your IDE Run Configurations.
3. Run `org.example.Main`.

---

## 1. Database Schema & Test Data (`sql/create.sql`)

```sql
drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor
(
    id    int auto_increment primary key,
    name  varchar(100) not null,
    phone varchar(30)  not null
);

create table workout_class
(
    id            int auto_increment primary key,
    name          varchar(100) not null,
    weekday       varchar(30)  not null,
    start_time    time         not null,
    max_spots     int          not null check (max_spots > 0),
    instructor_id int          not null,
    constraint fk_workout_instructor
        foreign key (instructor_id) references instructor (id)
);

create table member
(
    id    int auto_increment primary key,
    name  varchar(100) not null,
    email varchar(150) not null unique
);

create table booking
(
    member_id        int not null,
    workout_class_id int not null,
    primary key (member_id, workout_class_id),
    constraint fk_booking_member
        foreign key (member_id) references member (id),
    constraint fk_booking_workout_class
        foreign key (workout_class_id) references workout_class (id)
);

insert into instructor (name, phone)
values ('Kalle Anka', '070-111 11 11'),
       ('Nalle Puh', '070-222 22 22'),
       ('Scooby Doo', '070-333 33 33');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Spinning', 'Monday', '17:30:00', 20, 1),
       ('Yoga', 'Monday', '19:00:00', 15, 2),
       ('Bodypump', 'Wednesday', '18:00:00', 25, 1),
       ('Crossfit', 'Friday', '16:30:00', 12, 2);

insert into member (name, email)
values ('Kajsa Anka', 'kajsa.anka@example.com'),
       ('Nasse', 'nasse@example.com'),
       ('Shaggy Rogers', 'shaggy.rogers@example.com');

insert into booking (member_id, workout_class_id)
values (1, 1),
       (1, 2),
       (1, 3),
       (2, 1),
       (2, 4),
       (3, 2);
```

---

## 2. SQL Queries & Answers

### Query 1: Workout classes on a specific weekday, ordered by start time
```sql
select * from workout_class
where weekday = 'Monday'
order by start_time asc;
```
**Result:**
| id | name | weekday | start_time | max_spots | instructor_id |
|---|---|---|---|---|---|
| 1 | Spinning | Monday | 17:30:00 | 20 | 1 |
| 2 | Yoga | Monday | 19:00:00 | 15 | 2 |

---

### Query 2: Workout classes with instructor name (`JOIN`)
```sql
select wc.name as pass,
       wc.weekday,
       wc.start_time,
       wc.max_spots,
       i.name as instructor
from workout_class wc
         join instructor i on wc.instructor_id = i.id
order by wc.id;
```
**Result:**
| pass | weekday | start_time | max_spots | instructor |
|---|---|---|---|---|
| Spinning | Monday | 17:30:00 | 20 | Kalle Anka |
| Yoga | Monday | 19:00:00 | 15 | Nalle Puh |
| Bodypump | Wednesday | 18:00:00 | 25 | Kalle Anka |
| Crossfit | Friday | 16:30:00 | 12 | Nalle Puh |

---

### Query 3: Number of workout classes per instructor (`GROUP BY`)
```sql
select i.id,
       i.name as instruktor,
       count(wc.id) as antal_pass
from instructor i
         left join workout_class wc on i.id = wc.instructor_id
group by i.id, i.name;
```
**Result:**
| id | instruktor | antal_pass |
|---|---|---|
| 1 | Kalle Anka | 2 |
| 2 | Nalle Puh | 2 |
| 3 | Scooby Doo | 0 |

---

### Query 4: Instructors without any workout classes (`LEFT JOIN`)
```sql
select i.id, i.name, i.phone
from instructor i
         left join workout_class wc on i.id = wc.instructor_id
where wc.id is null;
```
**Result:**
| id | name | phone |
|---|---|---|
| 3 | Scooby Doo | 070-333 33 33 |

---

### Query 5 (VG): Number of bookings per workout class (`LEFT JOIN` + `GROUP BY`)
```sql
select wc.id,
       wc.name as workout_class,
       wc.weekday,
       count(b.member_id) as booking_count
from workout_class wc
         left join booking b on wc.id = b.workout_class_id
group by wc.id, wc.name, wc.weekday
order by wc.id;
```
**Result:**
| id | workout_class | weekday | booking_count |
|---|---|---|---|
| 1 | Spinning | Monday | 2 |
| 2 | Yoga | Monday | 2 |
| 3 | Bodypump | Wednesday | 1 |
| 4 | Crossfit | Friday | 1 |

---

## 3. JPA Configuration & Java Code

### `src/main/resources/META-INF/persistence.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="[https://jakarta.ee/xml/ns/persistence](https://jakarta.ee/xml/ns/persistence)"
             xmlns:xsi="[http://www.w3.org/2001/XMLSchema-instance](http://www.w3.org/2001/XMLSchema-instance)"
             xsi:schemaLocation="[https://jakarta.ee/xml/ns/persistence](https://jakarta.ee/xml/ns/persistence) [https://jakarta.ee/xml/ns/persistence/persistence_3_1.xsd](https://jakarta.ee/xml/ns/persistence/persistence_3_1.xsd)"
             version="3.1">

    <persistence-unit name="gymPU" transaction-type="RESOURCE_LOCAL">
        <class>org.example.Instructor</class>
        <class>org.example.WorkoutClass</class>
        <class>org.example.Member</class>

        <properties>
            <property name="hibernate.hbm2ddl.auto" value="validate"/>
            <property name="hibernate.show_sql" value="true"/>
            <property name="hibernate.format_sql" value="true"/>
        </properties>
    </persistence-unit>

</persistence>
```

### `src/main/java/org/example/Instructor.java`
```java
package org.example;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Instructor() {
    }

    public Instructor(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void setWorkoutClasses(List<WorkoutClass> workoutClasses) {
        this.workoutClasses = workoutClasses;
    }

    @Override
    public String toString() {
        return "Instructor{id=" + id + ", name='" + name + "', phone='" + phone + "'}";
    }
}
```

### `src/main/java/org/example/WorkoutClass.java`
```java
package org.example;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String weekday;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "max_spots", nullable = false)
    private Integer maxSpots;

    @ManyToOne(optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    @ManyToMany(mappedBy = "workoutClasses")
    private Set<Member> members = new HashSet<>();

    public WorkoutClass() {
    }

    public WorkoutClass(String name, String weekday, LocalTime startTime, Integer maxSpots, Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public Integer getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(Integer maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public Set<Member> getMembers() {
        return members;
    }

    public void setMembers(Set<Member> members) {
        this.members = members;
    }

    @Override
    public String toString() {
        return "WorkoutClass{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", weekday='" + weekday + '\'' +
                ", startTime=" + startTime +
                ", maxSpots=" + maxSpots +
                ", instructor=" + (instructor != null ? instructor.getName() : null) +
                '}';
    }
}
```

### `src/main/java/org/example/Member.java`
```java
package org.example;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @ManyToMany
    @JoinTable(
            name = "booking",
            joinColumns = @JoinColumn(name = "member_id"),
            inverseJoinColumns = @JoinColumn(name = "workout_class_id")
    )
    private Set<WorkoutClass> workoutClasses = new HashSet<>();

    public Member() {
    }

    public Member(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public void bookWorkoutClass(WorkoutClass workoutClass) {
        this.workoutClasses.add(workoutClass);
        workoutClass.getMembers().add(this);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void setWorkoutClasses(Set<WorkoutClass> workoutClasses) {
        this.workoutClasses = workoutClasses;
    }

    @Override
    public String toString() {
        return "Member{id=" + id + ", name='" + name + "', email='" + email + "'}";
    }
}
```

### `src/main/java/org/example/WorkoutClassRepository.java`
```java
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
                            "SELECT DISTINCT m FROM Member m LEFT JOIN FETCH m.workoutClasses ORDER BY m.id",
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
                            "SELECT m FROM Member m LEFT JOIN FETCH m.workoutClasses WHERE m.id = :id",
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
```

### `src/main/java/org/example/Main.java`
```java
package org.example;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main() {
        String dbPassword = System.getenv("DB_PASSWORD");
        if (dbPassword == null || dbPassword.isBlank()) {
            throw new IllegalStateException("Environment variable DB_PASSWORD is missing! Set it in Run Configurations.");
        }

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:mysql://localhost:3306/gymdb");
        hikariConfig.setUsername("root");
        hikariConfig.setPassword(dbPassword);
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setMinimumIdle(2);

        HikariDataSource dataSource = new HikariDataSource(hikariConfig);

        Map<String, Object> props = new HashMap<>();
        props.put("jakarta.persistence.nonJtaDataSource", dataSource);

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("gymPU", props);
        WorkoutClassRepository repo = new WorkoutClassRepository(emf);

        try {
            IO.println(" 1. All initial workout classes (findAll) ===");
            List<WorkoutClass> allClasses = repo.findAll();
            allClasses.forEach(IO::println);

            IO.println("2. Creating a new workout class (create) ===");
            Instructor emil = repo.findInstructorById(3);
            WorkoutClass newClass = new WorkoutClass(
                    "Boxing",
                    "Monday",
                    LocalTime.of(18, 15),
                    18,
                    emil
            );
            WorkoutClass created = repo.create(newClass);
            IO.println("Created class: " + created);

            IO.println("3. Fetching workout class by id (findById) ===");
            WorkoutClass found = repo.findById(created.getId());
            IO.println("Found class: " + found);

            IO.println("4. All workout classes on Monday (findByWeekday) ===");
            List<WorkoutClass> mondayClasses = repo.findByWeekday("Monday");
            mondayClasses.forEach(IO::println);

            IO.println("5. Updating max spots to 25 (update) ===");
            WorkoutClass updated = repo.update(created.getId(), 25);
            IO.println("Updated class: " + updated);

            IO.println("6. Deleting the test workout class (delete) ===");
            boolean deleted = repo.delete(created.getId());
            IO.println("Deleted: " + deleted);

            IO.println(" 7. All workout classes after delete (findAll) ===");
            repo.findAll().forEach(IO::println);

            IO.println(" 8. All members and their initial bookings ===");
            List<Member> members = repo.findAllMembers();
            for (Member m : members) {
                IO.println(m + " -> Booked classes: " + m.getWorkoutClasses());
            }

            IO.println(" 9. Booking Shaggy Rogers (id=3) onto Spinning (id=1) ===");
            repo.bookMemberToClass(3, 1);

            IO.println(" 10. Shaggy Rogers' booked classes after booking ===");
            Member shaggy = repo.findMemberWithClassesById(3);
            IO.println(shaggy.getName() + " is booked on:");
            shaggy.getWorkoutClasses().forEach(IO::println);

        } finally {
            emf.close();
            dataSource.close();
        }
    }
}
```