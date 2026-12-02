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
            throw new IllegalArgumentException("Une séance de révision doit avoir une tâche.");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date de la séance est obligatoire.");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Les heures de début et de fin sont obligatoires.");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("L'heure de début doit être avant l'heure de fin.");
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