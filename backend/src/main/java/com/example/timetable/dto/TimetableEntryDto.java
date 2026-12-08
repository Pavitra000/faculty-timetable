package com.example.timetable.dto;

public record TimetableEntryDto(Integer slotId, Integer courseId, String courseCode, String courseName,
                                String specialization, String roomNumber,
                                String day, String startTime, String endTime) {}
