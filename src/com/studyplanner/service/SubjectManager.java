package com.studyplanner.service;

import com.studyplanner.model.Difficulty;
import com.studyplanner.model.Subject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SubjectManager {

    private List<Subject> subjects = new ArrayList<>();
    private ExamManager examManager;
    private TaskManager taskManager;

    public SubjectManager(ExamManager examManager, TaskManager taskManager) {
        if (examManager == null) {
            throw new IllegalArgumentException("Le gestionnaire d'examens est obligatoire.");
        }
        if (taskManager == null) {
            throw new IllegalArgumentException("Le gestionnaire de tâches est obligatoire.");
        }
        this.examManager = examManager;
        this.taskManager = taskManager;
    }

    public void add(Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("La matière ne peut pas être vide.");
        }
        for (Subject s : subjects) {
            if (s.getName().equalsIgnoreCase(subject.getName())) {
                throw new IllegalArgumentException("Une matière nommée « " + subject.getName() + " » existe déjà.");
            }
        }
        subjects.add(subject);
    }

    public List<Subject> getAll() {
        return Collections.unmodifiableList(subjects);
    }

    public List<Subject> searchByName(String text) {
        List<Subject> results = new ArrayList<>();
        if (text == null) {
            return results;
        }
        for (Subject s : subjects) {
            if (s.getName().toLowerCase().contains(text.toLowerCase())) {
                results.add(s);
            }
        }
        return results;
    }

    public Subject findById(int id) {
        for (Subject s : subjects) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public void update(int id, String name, int coefficient, Difficulty difficulty) {
        Subject subject = findById(id);
        if (subject == null) {
            throw new IllegalArgumentException("Matière avec l'ID " + id + " introuvable.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom de la matière ne peut pas être vide.");
        }
        for (Subject s : subjects) {
            if (s.getId() != id && s.getName().equalsIgnoreCase(name.trim())) {
                throw new IllegalArgumentException("Une matière nommée « " + name + " » existe déjà.");
            }
        }
        subject.update(name, coefficient, difficulty);
    }

    public boolean remove(int id) {
        Subject subject = findById(id);
        if (subject == null) {
            return false;
        }
        if (examManager.hasExamFor(subject)) {
            throw new IllegalArgumentException("Impossible de supprimer « " + subject.getName()
                    + " » : elle a des examens. Supprimez d'abord ses examens.");
        }
        if (taskManager.hasTaskFor(subject)) {
            throw new IllegalArgumentException("Impossible de supprimer « " + subject.getName()
                    + " » : elle a des tâches. Supprimez d'abord ses tâches.");
        }
        return subjects.remove(subject);
    }
}