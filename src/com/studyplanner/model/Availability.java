package com.studyplanner.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;

public class Availability {

    private static int nextId = 1;
    private final int id;

    private DayOfWeek day;
    private LocalTime start;
    private LocalTime end;

        private void validate(DayOfWeek day, LocalTime start, LocalTime end) {
        if (day == null) {
            throw new IllegalArgumentException("Day is required.");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end times are required.");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
    }
        public void update(DayOfWeek day, LocalTime start, LocalTime end) {
        validate(day, start, end);
        this.day = day;
        this.start = start;
        this.end = end;
    }

    public Availability(DayOfWeek day, LocalTime start, LocalTime end) {
        update(day, start, end);
        this.id = nextId;
        nextId++;
    }

        public int getId() {
        return id;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public int getDurationMinutes() {
        return (int) Duration.between(start, end).toMinutes();
    }
}
