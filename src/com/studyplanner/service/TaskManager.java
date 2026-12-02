package com.studyplanner.service;

import com.studyplanner.model.Priority;
import com.studyplanner.model.Status;
import com.studyplanner.model.Subject;
import com.studyplanner.model.Task;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskManager {

    private List<Task> tasks = new ArrayList<>();

    // ---------- Ajouter / consulter ----------

    public void add(Task task) {
    if (task == null) {
        throw new IllegalArgumentException("La tâche ne peut pas être vide.");
    }
    for (Task t : tasks) {
        if (t.getSubject() == task.getSubject() && t.getDeadline().equals(task.getDeadline())
                && t.getTitle().equalsIgnoreCase(task.getTitle())) {
            throw new IllegalArgumentException("Une tâche « " + task.getTitle()
                    + " » existe déjà pour cette matière.");
        }
    }
    tasks.add(task);
}

    public List<Task> getAll() {
        return Collections.unmodifiableList(tasks);
    }

    public Task findById(int id) {
        for (Task t : tasks) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    // ---------- Modifier / supprimer ----------

    public void update(int id, String title, String description, Subject subject,LocalDateTime deadline, int estimatedMinutes, Priority priority) {
        Task task = findById(id);
        if (task == null) {
            throw new IllegalArgumentException("Tâche avec l'ID " + id + " introuvable.");
        }
        task.update(title, description, subject, deadline, estimatedMinutes, priority);
    }

    public boolean remove(int id) {
        Task task = findById(id);
        if (task == null) {
            return false;
        }
        return tasks.remove(task);
    }

    // ---------- Changer le statut ----------

    public void startTask(int id) {
        Task task = findById(id);
        if (task == null) {
            throw new IllegalArgumentException("Tâche avec l'ID " + id + " introuvable.");
        }
        task.start();
    }

    public void completeTask(int id) {
        Task task = findById(id);
        if (task == null) {
            throw new IllegalArgumentException("Tâche avec l'ID " + id + " introuvable.");
        }
        task.complete();
    }

    // ---------- Rechercher ----------

    public List<Task> searchByTitle(String text) {
        List<Task> results = new ArrayList<>();
        if (text == null) {
            return results;
        }
        for (Task t : tasks) {
            if (t.getTitle().toLowerCase().contains(text.toLowerCase())) {
                results.add(t);
            }
        }
        return results;
    }

    // ---------- Filtrer ----------

    public List<Task> filterBySubject(Subject subject) {
        List<Task> results = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getSubject() == subject) {
                results.add(t);
            }
        }
        return results;
    }

    public List<Task> filterByPriority(Priority priority) {
        List<Task> results = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getPriority() == priority) {
                results.add(t);
            }
        }
        return results;
    }

    public List<Task> filterByStatus(Status status) {
        List<Task> results = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getStatus() == status) {
                results.add(t);
            }
        }
        return results;
    }

    public List<Task> filterByDeadlineBefore(LocalDateTime limit) {
        List<Task> results = new ArrayList<>();
        if (limit == null) {
            return results;
        }
        for (Task t : tasks) {
            if (t.getDeadline().isBefore(limit)) {
                results.add(t);
            }
        }
        return results;
    }

    public boolean hasTaskFor(Subject subject) {
        for (Task t : tasks) {
            if (t.getSubject() == subject) {
                return true;
            }
        }
        return false;
    }
}