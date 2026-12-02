package com.studyplanner.service;

import com.studyplanner.model.Exam;
import com.studyplanner.model.Status;
import com.studyplanner.model.StudySession;
import com.studyplanner.model.Subject;
import com.studyplanner.model.Task;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalTime;
import com.studyplanner.model.Availability;
import java.time.Duration;
import java.util.Collections;

public class StudyPlanner {

    private TaskManager taskManager;
    private ExamManager examManager;
    private AvailabilityManager availabilityManager;
    private List<StudySession> sessions = new ArrayList<>();
    private List<Task> tasksToPlan = new ArrayList<>();
    private int[] remaining = new int[0];


    public StudyPlanner(TaskManager taskManager, ExamManager examManager,
                        AvailabilityManager availabilityManager) {
        if (taskManager == null || examManager == null || availabilityManager == null) {
            throw new IllegalArgumentException("Tous les gestionnaires sont obligatoires.");
        }
        this.taskManager = taskManager;
        this.examManager = examManager;
        this.availabilityManager = availabilityManager;
    }
        private long daysUntil(LocalDate date) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), date);
        return Math.max(0, days);
    }

    private Exam findNextExam(Subject subject) {
        for (Exam e : examManager.getUpcoming()) {
            if (e.getSubject() == subject) {
                return e;
            }
        }
        return null;
    }
        public double computeScore(Task task) {
        Subject subject = task.getSubject();

        long daysToDeadline = daysUntil(task.getDeadline().toLocalDate());
        double deadlineUrgency = 10.0 / (daysToDeadline + 1);

        double examUrgency = 0;
        Exam nextExam = findNextExam(subject);
        if (nextExam != null) {
            long daysToExam = daysUntil(nextExam.getDate().toLocalDate());
            examUrgency = 10.0 / (daysToExam + 1);
        }

        int priority = task.getPriority().ordinal() + 1;
        int difficulty = subject.getDifficulty().ordinal() + 1;
        int coefficient = subject.getCoefficient();

        return 2 * deadlineUrgency
                + 2 * priority
                + examUrgency
                + coefficient
                + difficulty;
    }
        private List<Task> getTasksToPlan() {
        List<Task> results = new ArrayList<>();
        for (Task t : taskManager.getAll()) {
            if (t.getStatus() != Status.TERMINEE) {
                results.add(t);
            }
        }
        results.sort((a, b) -> Double.compare(computeScore(b), computeScore(a)));
        return results;
    }
        private void planDay(LocalDate date) {
        int budget = availabilityManager.getStudyMinutes(date.getDayOfWeek());

        for (Availability slot : availabilityManager.getByDay(date.getDayOfWeek())) {
            LocalTime cursor = slot.getStart();

            if (date.equals(LocalDate.now()) && cursor.isBefore(LocalTime.now())) {
                cursor = LocalTime.now().withSecond(0).withNano(0);
            }

            for (int i = 0; i < tasksToPlan.size(); i++) {
                if (budget <= 0 || !cursor.isBefore(slot.getEnd())) {
                    break;
                }
                if (remaining[i] <= 0) {
                    continue;
                }

                                Task task = tasksToPlan.get(i);

                int slotLeft = (int) Duration.between(cursor, slot.getEnd()).toMinutes();
                int untilDeadline = (int) Duration.between(LocalDateTime.of(date, cursor), task.getDeadline()).toMinutes();
                if (untilDeadline <= 0) {
                    continue;
                }

                int length = Math.min(Math.min(remaining[i], budget), Math.min(slotLeft, untilDeadline));
                LocalTime end = cursor.plusMinutes(length);

                sessions.add(new StudySession(task, date, cursor, end));
                remaining[i] -= length;
                budget -= length;
                cursor = end;
            }
        }
    }
    public void generate() {
        sessions.clear();
        tasksToPlan = getTasksToPlan();
        remaining = new int[tasksToPlan.size()];

        LocalDate lastDeadline = LocalDate.now();
        for (int i = 0; i < tasksToPlan.size(); i++) {
            Task t = tasksToPlan.get(i);
            remaining[i] = t.getEstimatedMinutes();
            LocalDate deadline = t.getDeadline().toLocalDate();
            if (deadline.isAfter(lastDeadline)) {
                lastDeadline = deadline;
            }
        }

        LocalDate date = LocalDate.now();
        while (!date.isAfter(lastDeadline)) {
            planDay(date);
            date = date.plusDays(1);
        }
    }
        public List<StudySession> getSessions() {
        return Collections.unmodifiableList(sessions);
    }

    public List<StudySession> getSessionsForDay(LocalDate date) {
        List<StudySession> results = new ArrayList<>();
        for (StudySession s : sessions) {
            if (s.getDate().equals(date)) {
                results.add(s);
            }
        }
        return results;
    }

    public List<StudySession> getSessionsForWeek(LocalDate startDate) {
        List<StudySession> results = new ArrayList<>();
        LocalDate endDate = startDate.plusDays(6);
        for (StudySession s : sessions) {
            if (!s.getDate().isBefore(startDate) && !s.getDate().isAfter(endDate)) {
                results.add(s);
            }
        }
        return results;
    }

    public List<Task> getUnplannedTasks() {
        List<Task> results = new ArrayList<>();
        for (int i = 0; i < tasksToPlan.size(); i++) {
            if (remaining[i] > 0) {
                results.add(tasksToPlan.get(i));
            }
        }
        return results;
    }

    public int getMissingMinutes(Task task) {
        for (int i = 0; i < tasksToPlan.size(); i++) {
            if (tasksToPlan.get(i) == task) {
                return remaining[i];
            }
        }
        return 0;
    }
}
