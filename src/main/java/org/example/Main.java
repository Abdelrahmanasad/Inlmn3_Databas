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