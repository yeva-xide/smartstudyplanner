package com.studyplanner.ui;

import com.studyplanner.model.Availability;
import com.studyplanner.model.Difficulty;
import com.studyplanner.model.Exam;
import com.studyplanner.model.Priority;
import com.studyplanner.model.Status;
import com.studyplanner.model.StudySession;
import com.studyplanner.model.Subject;
import com.studyplanner.model.Task;
import com.studyplanner.service.AvailabilityManager;
import com.studyplanner.service.ExamManager;
import com.studyplanner.service.StudyPlanner;
import com.studyplanner.service.SubjectManager;
import com.studyplanner.service.TaskManager;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.time.format.ResolverStyle;

/**
 * Interface console de l'application : affiche les menus, lit les saisies
 * de l'utilisateur et appelle les managers et le planificateur.
 * Aucune règle métier ici : les validations sont faites dans les classes du
 * modèle et des services.
 */
public class ConsoleMenu {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private Scanner scanner = new Scanner(System.in);

    // Les managers sont créés UNE seule fois ici, puis partagés.
    private ExamManager examManager = new ExamManager();
    private TaskManager taskManager = new TaskManager();
    private SubjectManager subjectManager = new SubjectManager(examManager, taskManager);
    private AvailabilityManager availabilityManager = new AvailabilityManager(120);
    private StudyPlanner planner = new StudyPlanner(taskManager, examManager, availabilityManager);

    private boolean planningGenerated = false;

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== SMART STUDY PLANNER =====");
            System.out.println("1. Matières");
            System.out.println("2. Examens");
            System.out.println("3. Tâches");
            System.out.println("4. Disponibilités");
            System.out.println("5. Planning de révision");
            System.out.println("9. Charger des données d'exemple");
            System.out.println("0. Quitter");

            int choice = readInt("Votre choix : ");
            switch (choice) {
                case 1:
                    subjectMenu();
                    break;
                case 2:
                    examMenu();
                    break;
                case 3:
                    taskMenu();
                    break;
                case 4:
                    availabilityMenu();
                    break;
                case 5:
                    planningMenu();
                    break;
                case 9:
                    loadSampleData();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
        System.out.println("Au revoir !");
        scanner.close();
    }

    private void subjectMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- MATIÈRES ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Afficher la liste");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("5. Rechercher par nom");
            System.out.println("0. Retour");

            int choice = readInt("Votre choix : ");
            try {
                switch (choice) {
                    case 1:
                        addSubject();
                        break;
                    case 2:
                        printSubjects(subjectManager.getAll());
                        break;
                    case 3:
                        updateSubject();
                        break;
                    case 4:
                        removeSubject();
                        break;
                    case 5:
                        String text = readText("Texte à rechercher : ");
                        printSubjects(subjectManager.searchByName(text));
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void addSubject() {
        String name = readText("Nom : ");
        int coefficient = readInt("Coefficient (1 à 5) : ");
        Difficulty difficulty = readDifficulty();
        Subject subject = new Subject(name, coefficient, difficulty);
        subjectManager.add(subject);
        System.out.println("Matière ajoutée (ID " + subject.getId() + ").");
    }

    private void updateSubject() {
        Subject subject = selectSubject();
        if (subject == null) {
            return;
        }
        String name = readText("Nouveau nom : ");
        int coefficient = readInt("Nouveau coefficient (1 à 5) : ");
        Difficulty difficulty = readDifficulty();
        subjectManager.update(subject.getId(), name, coefficient, difficulty);
        System.out.println("Matière modifiée.");
    }

    private void removeSubject() {
        Subject subject = selectSubject();
        if (subject == null) {
            return;
        }
        subjectManager.remove(subject.getId());
        System.out.println("Matière supprimée.");
    }

    private void printSubjects(List<Subject> subjects) {
        if (subjects.isEmpty()) {
            System.out.println("Aucune matière.");
            return;
        }
        for (Subject s : subjects) {
            System.out.println(s.getId() + " | " + s.getName()
                    + " | coef " + s.getCoefficient()
                    + " | difficulté " + s.getDifficulty());
        }
    }

    // =====================================================================
    // 2. Examens
    // =====================================================================

    private void examMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- EXAMENS ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Afficher tous les examens (triés par date)");
            System.out.println("3. Afficher les examens à venir");
            System.out.println("4. Modifier");
            System.out.println("5. Supprimer");
            System.out.println("0. Retour");

            int choice = readInt("Votre choix : ");
            try {
                switch (choice) {
                    case 1:
                        addExam();
                        break;
                    case 2:
                        printExams(examManager.getAllSortedByDate());
                        break;
                    case 3:
                        printExams(examManager.getUpcoming());
                        break;
                    case 4:
                        updateExam();
                        break;
                    case 5:
                        removeExam();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void addExam() {
        Subject subject = selectSubject();
        if (subject == null) {
            return;
        }
        String name = readText("Nom de l'examen : ");
        LocalDateTime date = readDateTime("Date de l'examen");
        Exam exam = new Exam(name, date, subject);
        examManager.add(exam);
        System.out.println("Examen ajouté (ID " + exam.getId() + ").");
    }

    private void updateExam() {
    printExams(examManager.getAllSortedByDate());
    if (examManager.getAll().isEmpty()) {
        return;
    }
    int id = readInt("ID de l'examen à modifier : ");
    Exam exam = examManager.findById(id);
    if (exam == null) {
        System.out.println("Examen introuvable.");
        return;
    }

    // On part des valeurs actuelles de l'examen
    String name = exam.getName();
    LocalDateTime date = exam.getDate();
    Subject subject = exam.getSubject();

    System.out.println("Que voulez-vous modifier ?");
    System.out.println("1. Nom");
    System.out.println("2. Date");
    System.out.println("3. Matière");
    int choice = readInt("Votre choix : ");

    switch (choice) {
        case 1:
            name = readText("Nouveau nom : ");
            break;
        case 2:
            date = readDateTime("Nouvelle date");
            break;
        case 3:
            subject = selectSubject();
            if (subject == null) {
                return;
            }
            break;
        default:
            System.out.println("Choix invalide.");
            return;
    }

    examManager.update(id, name, date, subject);
    System.out.println("Examen modifié.");
}

    private void removeExam() {
        printExams(examManager.getAllSortedByDate());
        if (examManager.getAll().isEmpty()) {
            return;
        }
        int id = readInt("ID de l'examen à supprimer : ");
        if (examManager.remove(id)) {
            System.out.println("Examen supprimé.");
        } else {
            System.out.println("Examen introuvable.");
        }
    }

    private void printExams(List<Exam> exams) {
        if (exams.isEmpty()) {
            System.out.println("Aucun examen.");
            return;
        }
        for (Exam e : exams) {
    long days = e.daysRemaining();
    String countdown;
    if (days > 0) {
        countdown = "J-" + days;
    } else if (days == 0) {
        countdown = "aujourd'hui";
    } else {
        countdown = "passé";
    }
    System.out.println(e.getId() + " | " + e.getName()
            + " | " + e.getSubject().getName()
            + " | " + formatDateTime(e.getDate())
            + " | " + countdown);
}
    }

    // =====================================================================
    // 3. Tâches
    // =====================================================================

    private void taskMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- TÂCHES ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Afficher la liste");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("5. Démarrer une tâche (en cours)");
            System.out.println("6. Terminer une tâche");
            System.out.println("7. Rechercher par titre");
            System.out.println("8. Filtrer");
            System.out.println("0. Retour");

            int choice = readInt("Votre choix : ");
            try {
                switch (choice) {
                    case 1:
                        addTask();
                        break;
                    case 2:
                        printTasks(taskManager.getAll());
                        break;
                    case 3:
                        updateTask();
                        break;
                    case 4:
                        removeTask();
                        break;
                    case 5:
                        printTasks(taskManager.getAll());
                        taskManager.startTask(readInt("ID de la tâche à démarrer : "));
                        System.out.println("Tâche en cours.");
                        break;
                    case 6:
                        printTasks(taskManager.getAll());
                        taskManager.completeTask(readInt("ID de la tâche terminée : "));
                        System.out.println("Tâche terminée.");
                        break;
                    case 7:
                        String text = readText("Texte à rechercher : ");
                        printTasks(taskManager.searchByTitle(text));
                        break;
                    case 8:
                        filterTasks();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void addTask() {
        Subject subject = selectSubject();
        if (subject == null) {
            return;
        }
        showNextExamInfo(subject);
        String title = readText("Titre : ");
        String description = readOptionalText("Description (facultative) : ");
        LocalDateTime deadline = readDateTime("Date limite");
        int minutes = readInt("Durée estimée (en minutes) : ");
        Priority priority = readPriority();
        Task task = new Task(title, description, subject, deadline, minutes, priority);
        taskManager.add(task);
        System.out.println("Tâche ajoutée (ID " + task.getId() + ").");
    }

    private void updateTask() {
        printTasks(taskManager.getAll());
        if (taskManager.getAll().isEmpty()) {
            return;
        }
        int id = readInt("ID de la tâche à modifier : ");
        Task task = taskManager.findById(id);
        if (task == null) {
            System.out.println("Tâche introuvable.");
            return;
        }

        // Étape 2 : on part des valeurs actuelles de la tâche
        String title = task.getTitle();
        String description = task.getDescription();
        Subject subject = task.getSubject();
        LocalDateTime deadline = task.getDeadline();
        int minutes = task.getEstimatedMinutes();
        Priority priority = task.getPriority();

        // Étape 3 : on demande ce qu'il faut modifier
        System.out.println("Que voulez-vous modifier ?");
        System.out.println("1. Titre");
        System.out.println("2. Description");
        System.out.println("3. Matière");
        System.out.println("4. Date limite");
        System.out.println("5. Durée");
        System.out.println("6. Priorité");
        int choice = readInt("Votre choix : ");

        switch (choice) {
            case 1:
                title = readText("Nouveau titre : ");
                break;
            case 2:
                description = readOptionalText("Nouvelle description (facultative) : ");
                break;
            case 3:
                subject = selectSubject();
                if (subject == null) {
                    return;
                }
                showNextExamInfo(subject);
                break;
            case 4:
                deadline = readDateTime("Nouvelle date limite");
                break;
            case 5:
                minutes = readInt("Nouvelle durée estimée (en minutes) : ");
                break;
            case 6:
                priority = readPriority();
                break;
            default:
                System.out.println("Choix invalide.");
                return;
        }

        // Étape 4 : on enregistre (seule la variable choisie a changé)
        taskManager.update(id, title, description, subject, deadline, minutes, priority);
        System.out.println("Tâche modifiée.");
    }

    private void removeTask() {
        printTasks(taskManager.getAll());
        if (taskManager.getAll().isEmpty()) {
            return;
        }
        int id = readInt("ID de la tâche à supprimer : ");
        if (taskManager.remove(id)) {
            System.out.println("Tâche supprimée.");
        } else {
            System.out.println("Tâche introuvable.");
        }
    }

    private void filterTasks() {
        System.out.println("Filtrer par : 1. Matière  2. Priorité  3. État  4. Date limite avant...");
        int choice = readInt("Votre choix : ");
        switch (choice) {
            case 1:
                Subject subject = selectSubject();
                if (subject != null) {
                    printTasks(taskManager.filterBySubject(subject));
                }
                break;
            case 2:
                printTasks(taskManager.filterByPriority(readPriority()));
                break;
            case 3:
                printTasks(taskManager.filterByStatus(readStatus()));
                break;
            case 4:
                LocalDate limit = readDate("Afficher les tâches à rendre avant le");
                printTasks(taskManager.filterByDeadlineBefore(limit.atStartOfDay()));
                break;
            default:
                System.out.println("Choix invalide.");
        }
    }

    /** Affiche, pour information, le prochain examen de la matière choisie. */
    private void showNextExamInfo(Subject subject) {
        for (Exam e : examManager.getUpcoming()) {
            if (e.getSubject() == subject) {
                System.out.println("ℹ Vous avez un examen de " + subject.getName()
                        + " le " + formatDateTime(e.getDate())
                        + " (dans " + e.daysRemaining() + " jours).");
                return;
            }
        }
    }

    private void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("Aucune tâche.");
            return;
        }
        for (Task t : tasks) {
            System.out.println(t.getId() + " | " + t.getTitle()
                    + " | " + t.getSubject().getName()
                    + " | avant le " + formatDateTime(t.getDeadline())
                    + " | " + t.getEstimatedMinutes() + " min"
                    + " | priorité " + t.getPriority()
                    + " | " + t.getStatus());
        }
    }

    private void availabilityMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- DISPONIBILITÉS ---");
            System.out.println("Maximum de révision par jour : "
                    + formatMinutes(availabilityManager.getMaxMinutesPerDay()));
            System.out.println("1. Ajouter un créneau");
            System.out.println("2. Afficher les créneaux");
            System.out.println("3. Modifier un créneau");
            System.out.println("4. Supprimer un créneau");
            System.out.println("5. Changer le maximum de révision par jour");
            System.out.println("0. Retour");

            int choice = readInt("Votre choix : ");
            try {
                switch (choice) {
                    case 1:
                        addAvailability();
                        break;
                    case 2:
                        printAvailabilities();
                        break;
                    case 3:
                        updateAvailability();
                        break;
                    case 4:
                        removeAvailability();
                        break;
                    case 5:
                        int max = readInt("Nouveau maximum (en minutes, ex. 120 pour 2h) : ");
                        availabilityManager.setMaxMinutesPerDay(max);
                        System.out.println("Maximum modifié.");
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void addAvailability() {
        DayOfWeek day = readDayOfWeek();
        LocalTime start = readTime("Heure de début");
        LocalTime end = readTime("Heure de fin");
        Availability availability = new Availability(day, start, end);
        availabilityManager.add(availability);
        System.out.println("Créneau ajouté (ID " + availability.getId() + ").");
    }

    private void updateAvailability() {
        printAvailabilities();
        if (availabilityManager.getAll().isEmpty()) {
            return;
        }
        int id = readInt("ID du créneau à modifier : ");
        if (availabilityManager.findById(id) == null) {
            System.out.println("Créneau introuvable.");
            return;
        }
        DayOfWeek day = readDayOfWeek();
        LocalTime start = readTime("Nouvelle heure de début");
        LocalTime end = readTime("Nouvelle heure de fin");
        availabilityManager.update(id, day, start, end);
        System.out.println("Créneau modifié.");
    }

    private void removeAvailability() {
        printAvailabilities();
        if (availabilityManager.getAll().isEmpty()) {
            return;
        }
        int id = readInt("ID du créneau à supprimer : ");
        if (availabilityManager.remove(id)) {
            System.out.println("Créneau supprimé.");
        } else {
            System.out.println("Créneau introuvable.");
        }
    }

    private void printAvailabilities() {
        if (availabilityManager.getAll().isEmpty()) {
            System.out.println("Aucun créneau.");
            return;
        }
        for (DayOfWeek day : DayOfWeek.values()) {
            for (Availability a : availabilityManager.getByDay(day)) {
                System.out.println(a.getId() + " | " + dayName(day)
                        + " | " + a.getStart().format(TIME_FORMAT)
                        + " - " + a.getEnd().format(TIME_FORMAT)
                        + " | " + formatMinutes(a.getDurationMinutes()));
            }
        }
    }

    // =====================================================================
    // 5. Planning de révision
    // =====================================================================

    private void planningMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- PLANNING DE RÉVISION ---");
            System.out.println("1. Générer le planning");
            System.out.println("2. Voir le planning d'un jour");
            System.out.println("3. Voir le planning d'une semaine");
            System.out.println("4. Voir les tâches non planifiables");
            System.out.println("5. Voir les scores de priorité des tâches");
            System.out.println("0. Retour");

            int choice = readInt("Votre choix : ");
            try {
                switch (choice) {
                    case 1:
                        generatePlanning();
                        break;
                    case 2:
                        if (checkGenerated()) {
                            LocalDate date = readDate("Jour à afficher");
                            printDay(date);
                        }
                        break;
                    case 3:
                        if (checkGenerated()) {
                            LocalDate start = readDate("Premier jour de la semaine");
                            for (int i = 0; i < 7; i++) {
                                printDay(start.plusDays(i));
                            }
                        }
                        break;
                    case 4:
                        if (checkGenerated()) {
                            printUnplannedTasks();
                        }
                        break;
                    case 5:
                        printScores();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void generatePlanning() {
        planner.generate();
        planningGenerated = true;
        System.out.println("Planning généré : " + planner.getSessions().size() + " séance(s).");
        printUnplannedTasks();
    }

    private boolean checkGenerated() {
        if (!planningGenerated) {
            System.out.println("Générez d'abord le planning (option 1).");
            return false;
        }
        planner.generate();
        return true;
    }

    private void printDay(LocalDate date) {
        List<StudySession> sessions = planner.getSessionsForDay(date);
        System.out.println();
        System.out.println(dayName(date.getDayOfWeek()) + " " + date.format(DATE_FORMAT) + " :");
        if (sessions.isEmpty()) {
            System.out.println("   (aucune séance)");
            return;
        }
        int total = 0;
        for (StudySession s : sessions) {
            System.out.println("   " + s.getStart().format(TIME_FORMAT)
                    + " - " + s.getEnd().format(TIME_FORMAT)
                    + " | " + s.getTask().getTitle()
                    + " (" + s.getTask().getSubject().getName() + ")");
            total += s.getDurationMinutes();
        }
        System.out.println("   Total : " + formatMinutes(total));
    }

    private void printUnplannedTasks() {
        List<Task> unplanned = planner.getUnplannedTasks();
        if (unplanned.isEmpty()) {
            System.out.println("Toutes les tâches ont pu être planifiées.");
            return;
        }
        System.out.println("⚠ Tâches qui ne peuvent pas être entièrement planifiées avant leur date limite :");
        for (Task t : unplanned) {
            System.out.println("   - " + t.getTitle() + " : il manque "
                    + formatMinutes(planner.getMissingMinutes(t)));
        }
    }

    private void printScores() {
        if (taskManager.getAll().isEmpty()) {
            System.out.println("Aucune tâche.");
            return;
        }
        for (Task t : taskManager.getAll()) {
            if (t.getStatus() == Status.TERMINEE)
                continue;
            System.out.printf("%d | %s | score %.2f | %s%n",
                    t.getId(), t.getTitle(), planner.computeScore(t), t.getStatus());
        }
    }

    // =====================================================================
    // Données d'exemple (exemple de l'énoncé, avec des dates à partir
    // d'aujourd'hui)
    // =====================================================================

    private void loadSampleData() {
        try {
            LocalDate today = LocalDate.now();

            Subject java = new Subject("Programmation Java", 3, Difficulty.HIGH);
            Subject db = new Subject("Bases de données", 2, Difficulty.MEDIUM);
            Subject algo = new Subject("Algorithmique", 3, Difficulty.HIGH);
            subjectManager.add(java);
            subjectManager.add(db);
            subjectManager.add(algo);

            examManager.add(new Exam("Examen Java", today.plusDays(9).atTime(9, 0), java));
            examManager.add(new Exam("Examen BD", today.plusDays(12).atTime(9, 0), db));
            examManager.add(new Exam("Examen Algo", today.plusDays(14).atTime(9, 0), algo));

            taskManager.add(new Task("Réviser les chapitres Java", "", java,
                    today.plusDays(9).atTime(9, 0), 360, Priority.HIGH));
            taskManager.add(new Task("Exercices SQL", "", db,
                    today.plusDays(12).atTime(9, 0), 240, Priority.MEDIUM));
            taskManager.add(new Task("Réviser les tris et la récursivité", "", algo,
                    today.plusDays(14).atTime(9, 0), 300, Priority.MEDIUM));

            for (DayOfWeek day : DayOfWeek.values()) {
                availabilityManager.add(new Availability(day, LocalTime.of(18, 0), LocalTime.of(21, 0)));
            }
            availabilityManager.setMaxMinutesPerDay(120);

            System.out.println("Données d'exemple chargées : 3 matières, 3 examens, 3 tâches,");
            System.out.println("un créneau de 18:00 à 21:00 chaque jour et 2h de révision maximum par jour.");
        } catch (IllegalArgumentException e) {
            System.out.println("Impossible de charger les données d'exemple : " + e.getMessage());
        }
    }

    // =====================================================================
    // Outils de saisie
    // =====================================================================

    private int readInt(String message) {
        while (true) {
            System.out.print(message);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez entrer un nombre entier.");
            }
        }
    }

    private String readText(String message) {
        while (true) {
            System.out.print(message);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Ce champ ne peut pas être vide.");
        }
    }

    private String readOptionalText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private LocalDate readDate(String message) {
        while (true) {
            System.out.print(message + " (jj/mm/aaaa) : ");
            String line = scanner.nextLine().trim();
            try {
                return LocalDate.parse(line, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Date invalide. Exemple : 15/12/2026");
            }
        }
    }

    private LocalTime readTime(String message) {
        while (true) {
            System.out.print(message + " (hh:mm) : ");
            String line = scanner.nextLine().trim();
            try {
                return LocalTime.parse(line, TIME_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Heure invalide. Exemple : 14:30");
            }
        }
    }

    private LocalDateTime readDateTime(String message) {
        LocalDate date = readDate(message);
        LocalTime time = readTime("Heure");
        return LocalDateTime.of(date, time);
    }

    private Difficulty readDifficulty() {
        while (true) {
            int choice = readInt("Difficulté (1. Faible  2. Moyenne  3. Élevée) : ");
            if (choice >= 1 && choice <= 3) {
                return Difficulty.values()[choice - 1];
            }
            System.out.println("Choix invalide.");
        }
    }

    private Priority readPriority() {
        while (true) {
            int choice = readInt("Priorité (1. Basse  2. Moyenne  3. Haute) : ");
            if (choice >= 1 && choice <= 3) {
                return Priority.values()[choice - 1];
            }
            System.out.println("Choix invalide.");
        }
    }

    private Status readStatus() {
        while (true) {
            int choice = readInt("État (1. À faire  2. En cours  3. Terminée) : ");
            if (choice >= 1 && choice <= 3) {
                return Status.values()[choice - 1];
            }
            System.out.println("Choix invalide.");
        }
    }

    private DayOfWeek readDayOfWeek() {
        while (true) {
            int choice = readInt(
                    "Jour (1. Lundi  2. Mardi  3. Mercredi  4. Jeudi  5. Vendredi  6. Samedi  7. Dimanche) : ");
            if (choice >= 1 && choice <= 7) {
                return DayOfWeek.of(choice);
            }
            System.out.println("Choix invalide.");
        }
    }

    /**
     * Affiche les matières et demande d'en choisir une par son ID. Renvoie null
     * s'il n'y en a aucune.
     */
    private Subject selectSubject() {
        if (subjectManager.getAll().isEmpty()) {
            System.out.println("Aucune matière : ajoutez d'abord une matière.");
            return null;
        }
        printSubjects(subjectManager.getAll());
        while (true) {
            int id = readInt("ID de la matière : ");
            Subject subject = subjectManager.findById(id);
            if (subject != null) {
                return subject;
            }
            System.out.println("Matière introuvable.");
        }
    }

    // =====================================================================
    // Outils d'affichage
    // =====================================================================

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATE_FORMAT) + " à " + dateTime.format(TIME_FORMAT);
    }

    private String formatMinutes(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        if (h == 0) {
            return m + " min";
        }
        return m == 0 ? h + "h" : h + "h" + String.format("%02d", m);
    }

    private String dayName(DayOfWeek day) {
        String name = day.getDisplayName(TextStyle.FULL, Locale.FRENCH);
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
}
