package com.example.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "room")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Integer roomId;

    @Column(name = "room_number", nullable = false)
    private String roomNumber;

    public Integer getRoomId() { return roomId; }
    public String getRoomNumber() { return roomNumber; }
}
