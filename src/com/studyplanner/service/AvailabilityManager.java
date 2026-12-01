package com.studyplanner.service;

import com.studyplanner.model.Availability;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AvailabilityManager {

    private List<Availability> availabilities = new ArrayList<>();
    private int maxMinutesPerDay;

    public AvailabilityManager(int maxMinutesPerDay) {
        setMaxMinutesPerDay(maxMinutesPerDay);
    }

    public void setMaxMinutesPerDay(int maxMinutesPerDay) {
        if (maxMinutesPerDay <= 0 || maxMinutesPerDay > 1440) {
            throw new IllegalArgumentException("Max study time per day must be between 1 and 1440 minutes.");
        }
        this.maxMinutesPerDay = maxMinutesPerDay;
    }

    public int getMaxMinutesPerDay() {
        return maxMinutesPerDay;

    }
    public void add(Availability availability) {
        if (availability == null) {
            throw new IllegalArgumentException("Availability cannot be null.");
        }
        for (Availability a : availabilities) {
            if (overlaps(a, availability)) {
                throw new IllegalArgumentException("This slot overlaps an existing slot on "
                        + a.getDay() + " (" + a.getStart() + " - " + a.getEnd() + ").");
            }
        }
        availabilities.add(availability);
    }
        public List<Availability> getAll() {
        return Collections.unmodifiableList(availabilities);
    }

    public Availability findById(int id) {
        for (Availability a : availabilities) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    public List<Availability> getByDay(DayOfWeek day) {
        List<Availability> results = new ArrayList<>();
        for (Availability a : availabilities) {
            if (a.getDay() == day) {
                results.add(a);
            }
        }
        results.sort((x, y) -> x.getStart().compareTo(y.getStart()));
        return results;
    }

    public boolean remove(int id) {
        Availability availability = findById(id);
        if (availability == null) {
            return false;
        }
        return availabilities.remove(availability);
    }
        public void update(int id, DayOfWeek day, LocalTime start, LocalTime end) {
        Availability availability = findById(id);
        if (availability == null) {
            throw new IllegalArgumentException("Availability with ID " + id + " not found.");
        }

        DayOfWeek oldDay = availability.getDay();
        LocalTime oldStart = availability.getStart();
        LocalTime oldEnd = availability.getEnd();

        availability.update(day, start, end);

        for (Availability a : availabilities) {
            if (a != availability && overlaps(a, availability)) {
                availability.update(oldDay, oldStart, oldEnd);
                throw new IllegalArgumentException("This slot overlaps an existing slot on "
                        + a.getDay() + " (" + a.getStart() + " - " + a.getEnd() + ").");
            }
        }
    }
        private boolean overlaps(Availability a, Availability b) {
        return a.getDay() == b.getDay()
                && a.getStart().isBefore(b.getEnd())
                && b.getStart().isBefore(a.getEnd());
    }
        public int getStudyMinutes(DayOfWeek day) {
        int total = 0;
        for (Availability a : getByDay(day)) {
            total += a.getDurationMinutes();
        }
        return Math.min(total, maxMinutesPerDay);
    }
}
