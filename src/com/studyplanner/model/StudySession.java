package com.studyplanner.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class StudySession {

    private static int nextId = 1;
    private final int id;

    private Task task;
    private LocalDate date;
    private LocalTime start;
    private LocalTime end;

        private void validate(Task task, LocalDate date, LocalTime start, LocalTime end) {
        if (task == null) {
            throw new IllegalArgumentException("A study session must have a task.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Session date is required.");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end times are required.");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
    }

    public void update(Task task, LocalDate date, LocalTime start, LocalTime end) {
        validate(task, date, start, end);
        this.task = task;
        this.date = date;
        this.start = start;
        this.end = end;
    }

    public StudySession(Task task, LocalDate date, LocalTime start, LocalTime end) {
        update(task, date, start, end);
        this.id = nextId;
        nextId++;
    }

        public int getId() {
        return id;
    }

    public Task getTask() {
        return task;
    }

    public LocalDate getDate() {
        return date;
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