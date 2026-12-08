package com.example.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "role", nullable = false)
    private String role; // ADMIN or FACULTY

    public Integer getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
