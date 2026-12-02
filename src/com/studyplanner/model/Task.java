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
            throw new IllegalArgumentException("Le titre de la tâche ne peut pas être vide.");
        }
        if (subject == null) {
            throw new IllegalArgumentException("Une tâche doit avoir une matière.");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("La date limite est obligatoire.");
        }
        
        if (estimatedMinutes <= 0 || estimatedMinutes > 6000) {
            throw new IllegalArgumentException("La durée estimée doit être comprise entre 1 et 6000 minutes (100 h).");
        }
        if (priority == null) {
            throw new IllegalArgumentException("La priorité est obligatoire.");
        }
    }

    public void update(String title, String description, Subject subject, LocalDateTime deadline,
                   int estimatedMinutes, Priority priority) {
    validate(title, subject, deadline, estimatedMinutes, priority);
    if (this.deadline == null || !deadline.equals(this.deadline)) {
        if (deadline.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La date limite ne peut pas être dans le passé.");
        }
    }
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
            throw new IllegalStateException("Seule une tâche « à faire » peut être démarrée.");
        }
        status = Status.EN_COURS;
    }

    public void complete() {
        if (status == Status.TERMINEE) {
            throw new IllegalStateException("Cette tâche est déjà terminée.");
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