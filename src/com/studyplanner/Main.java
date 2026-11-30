package com.studyplanner;

import com.studyplanner.model.Difficulty;
import com.studyplanner.model.Subject;
import com.studyplanner.service.ExamManager;
import com.studyplanner.service.SubjectManager;
import com.studyplanner.service.TaskManager;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String text;
        ExamManager examManager = new ExamManager();
        TaskManager taskManager = new TaskManager();
        SubjectManager subjectManager = new SubjectManager(examManager, taskManager);
        Subject s;
        List<Subject> results;
        int i;

        subjectManager.add(new Subject("Java", 3, Difficulty.HIGH));
        subjectManager.add(new Subject("Databases", 2, Difficulty.MEDIUM));
        subjectManager.add(new Subject("Algorithms", 3, Difficulty.HIGH));

        for (i = 0; i < subjectManager.getAll().size(); i++) {
            s = subjectManager.getAll().get(i);
            System.out.println(s.getId() + " | " + s.getName());
        }

        System.out.print("Search for a subject by name: ");
        text = scanner.nextLine();

        System.out.println("--- Search: '" + text + "' ---");
        results = subjectManager.searchByName(text);

        for (i = 0; i < results.size(); i++) {
            s = results.get(i);
            System.out.println(s.getId() + " | " + s.getName());
        }

        try {
            new SubjectManager(null, taskManager);
        } catch (IllegalArgumentException e) {
            System.out.println("OK, refusé : " + e.getMessage());
        }

        scanner.close();
    }
}