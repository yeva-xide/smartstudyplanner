package com.studyplanner.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Exam {
    private static int nextId = 1;
    private final int id;

    private String name;
    private LocalDateTime date;
    private Subject subject;

    public Exam(String name, LocalDateTime date, Subject subject) {
        update(name, date, subject);
        this.id = nextId;
        nextId++;
    }

    private void validate(String name, LocalDateTime date, Subject subject) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'examen ne peut pas être vide.");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date et l'heure de l'examen sont obligatoires.");
        }
        if (subject == null) {
            throw new IllegalArgumentException("Un examen doit avoir une matière.");
        }
    }

    public void update(String name, LocalDateTime dateTime, Subject subject) {
    validate(name, dateTime, subject);
    if (this.date == null || !dateTime.equals(this.date)) {
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La date de l'examen ne peut pas être dans le passé.");
        }
    }
    this.name = name.trim();
    this.subject = subject;
    this.date = dateTime;
}

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public Subject getSubject() {
        return subject;
    }

    public long daysRemaining() {
        return ChronoUnit.DAYS.between(LocalDate.now(), date.toLocalDate());
    }
}