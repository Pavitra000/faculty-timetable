package com.example.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "specialization")
public class Specialization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialization_id")
    private Integer specializationId;

    @Column(name = "name", nullable = false)
    private String name;

    public Integer getSpecializationId() { return specializationId; }
    public String getName() { return name; }
}
