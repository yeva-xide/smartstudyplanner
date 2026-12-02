package com.studyplanner.model;

import java.time.LocalDateTime;

public class Task {
    private static int nextId = 1;
    private final int id;
    private String title;
    private String description;
    private Subject subject;
    private LocalDateTime deadline;
    private int estimatedMinutes;
    private Priority priority;
    private Status status;

    public Task(String title, String description, Subject subject,
                LocalDateTime deadline, int estimatedMinutes, Priority priority) {
        update(title, description, subject, deadline, estimatedMinutes, priority);
        this.id = nextId++;
        this.status = Status.A_FAIRE;
    }

    private void validate(String title, Subject subject, LocalDateTime deadline,
                          int estimatedMinutes, Priority priority) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        if (subject == null) {
            throw new IllegalArgumentException("A task must have a subject.");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("Deadline is required.");
        }
        if (deadline.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Deadline cannot be in the past.");
        }
        if (estimatedMinutes <= 0 || estimatedMinutes > 6000)  {
            throw new IllegalArgumentException("La durée estimée doit être comprise entre 1 et 6000 minutes (100 h).");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }
    }

    public void update(String title, String description, Subject subject,LocalDateTime deadline, int estimatedMinutes, Priority priority) {
        validate(title, subject, deadline, estimatedMinutes, priority);
        this.title = title.trim();
        this.description = (description == null) ? "" : description.trim();
        this.subject = subject;
        this.deadline = deadline;
        this.estimatedMinutes = estimatedMinutes;
        this.priority = priority;
    }

    // ---------- Changement de statut ----------

    public void start() {
        if (status != Status.A_FAIRE) {
            throw new IllegalStateException("Only a task 'to do' can be started.");
        }
        status = Status.EN_COURS;
    }

    public void complete() {
        if (status == Status.TERMINEE) {
            throw new IllegalStateException("This task is already completed.");
        }
        status = Status.TERMINEE;
    }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Subject getSubject() { return subject; }
    public LocalDateTime getDeadline() { return deadline; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }
}