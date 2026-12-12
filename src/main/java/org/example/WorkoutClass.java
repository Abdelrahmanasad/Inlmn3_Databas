package org.example;

import jakarta.persistence.*;
import java.time.LocalTime;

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


    public WorkoutClass() {
    }


    public WorkoutClass(String name, String weekday, LocalTime startTime, Integer maxSpots, Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    // Getters och setters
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