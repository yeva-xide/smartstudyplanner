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
            throw new IllegalArgumentException("Le jour est obligatoire.");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Les heures de début et de fin sont obligatoires.");
        }
        if (start.equals(end)) {
            throw new IllegalArgumentException("L'heure de début et l'heure de fin ne peuvent pas être identiques.");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Un créneau ne peut pas passer minuit. "
                    + "Saisissez deux créneaux : un jusqu'à 23:59, puis un à partir de 00:00 le jour suivant.");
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