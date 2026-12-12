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