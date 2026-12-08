package com.unisphere.business;

import com.unisphere.dao.CourseDAO;
import com.unisphere.dao.JdbcCourseDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.JdbcStudyTaskDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.dao.StudyTaskDAO;
import com.unisphere.model.student.Student;
import com.unisphere.model.study.Course;
import com.unisphere.model.study.StudyDashboard;
import com.unisphere.model.study.StudyTask;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Logique métier du module UniStudy.
 * Garantit que chaque étudiant ne peut accéder qu'à ses propres cours et tâches.
 */
public class StudyBusiness {

    private static final Set<String> ALLOWED_PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH");
    private static final Set<String> ALLOWED_STATUSES = Set.of("TODO", "IN_PROGRESS", "DONE");

    private final CourseDAO courseDAO;
    private final StudyTaskDAO taskDAO;
    private final StudentDAO studentDAO;

    public StudyBusiness() {
        this(new JdbcCourseDAO(), new JdbcStudyTaskDAO(), new JdbcStudentDAO());
    }

    public StudyBusiness(CourseDAO courseDAO, StudyTaskDAO taskDAO, StudentDAO studentDAO) {
        this.courseDAO = courseDAO;
        this.taskDAO = taskDAO;
        this.studentDAO = studentDAO;
    }

    public List<Course> listCourses(int authenticatedStudentId) {
        ensureActiveStudent(authenticatedStudentId);
        return courseDAO.findByStudentId(authenticatedStudentId);
    }

    public Course createCourse(int authenticatedStudentId, Course input) {
        ensureActiveStudent(authenticatedStudentId);
        Course sanitized = validateCourse(authenticatedStudentId, input);
        return courseDAO.create(sanitized);
    }

    public Course updateCourse(int authenticatedStudentId, int courseId, Course input) {
        ensureActiveStudent(authenticatedStudentId);
        Course existing = requireOwnedCourse(authenticatedStudentId, courseId);
        Course sanitized = validateCourse(authenticatedStudentId, input);
        sanitized.setId(existing.getId());
        courseDAO.update(sanitized);
        return courseDAO.findById(existing.getId()).orElse(sanitized);
    }

    public void deleteCourse(int authenticatedStudentId, int courseId) {
        ensureActiveStudent(authenticatedStudentId);
        Course existing = requireOwnedCourse(authenticatedStudentId, courseId);
        if (!courseDAO.delete(existing.getId())) {
            throw new BusinessException("Cours introuvable.", 404);
        }
    }

    public List<StudyTask> listTasks(int authenticatedStudentId, String statusFilter, String priorityFilter, Integer courseId) {
        ensureActiveStudent(authenticatedStudentId);
        String normalizedStatus = normalizeOptionalEnum(statusFilter, ALLOWED_STATUSES, "Statut");
        String normalizedPriority = normalizeOptionalEnum(priorityFilter, ALLOWED_PRIORITIES, "Priorité");
        if (courseId != null) {
            requireOwnedCourse(authenticatedStudentId, courseId);
        }
        return taskDAO.findByStudentId(authenticatedStudentId, normalizedStatus, normalizedPriority, courseId);
    }

    public StudyTask createTask(int authenticatedStudentId, StudyTask input) {
        ensureActiveStudent(authenticatedStudentId);
        StudyTask sanitized = validateTask(authenticatedStudentId, input, false);
        return taskDAO.create(sanitized);
    }

    public StudyTask updateTask(int authenticatedStudentId, int taskId, StudyTask input) {
        ensureActiveStudent(authenticatedStudentId);
        StudyTask existing = requireOwnedTask(authenticatedStudentId, taskId);
        StudyTask sanitized = validateTask(authenticatedStudentId, input, true);
        sanitized.setId(existing.getId());
        taskDAO.update(sanitized);
        return taskDAO.findById(existing.getId()).orElse(sanitized);
    }

    public StudyTask updateTaskStatus(int authenticatedStudentId, int taskId, String status) {
        ensureActiveStudent(authenticatedStudentId);
        StudyTask existing = requireOwnedTask(authenticatedStudentId, taskId);
        String normalized = requireEnum(status, ALLOWED_STATUSES, "Statut");
        taskDAO.updateStatus(existing.getId(), authenticatedStudentId, normalized);
        return taskDAO.findById(existing.getId()).orElse(existing);
    }

    public void deleteTask(int authenticatedStudentId, int taskId) {
        ensureActiveStudent(authenticatedStudentId);
        StudyTask existing = requireOwnedTask(authenticatedStudentId, taskId);
        if (!taskDAO.delete(existing.getId())) {
            throw new BusinessException("Tâche introuvable.", 404);
        }
    }

    public StudyDashboard getDashboard(int authenticatedStudentId) {
        ensureActiveStudent(authenticatedStudentId);
        List<Course> courses = courseDAO.findByStudentId(authenticatedStudentId);
        List<StudyTask> tasks = taskDAO.findByStudentId(authenticatedStudentId, null, null, null);

        int todo = 0;
        int inProgress = 0;
        int done = 0;
        int highPending = 0;

        for (StudyTask task : tasks) {
            switch (task.getStatus()) {
                case "DONE" -> done++;
                case "IN_PROGRESS" -> inProgress++;
                default -> todo++;
            }
            if ("HIGH".equals(task.getPriority()) && !"DONE".equals(task.getStatus())) {
                highPending++;
            }
        }
        int totalTasks = tasks.size();
        int completionRate = totalTasks == 0 ? 0 : Math.round((done * 100.0f) / totalTasks);
        return new StudyDashboard(courses.size(), totalTasks, todo, inProgress, done, highPending, completionRate);
    }

    private void ensureActiveStudent(int studentId) {
        Student student = studentDAO.findStudentById(studentId)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable ou non autorisé.", 403));
        if (!student.isActive() || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new BusinessException("Accès réservé aux comptes étudiants actifs.", 403);
        }
    }

    private Course requireOwnedCourse(int studentId, int courseId) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new BusinessException("Cours introuvable.", 404));
        if (course.getStudentId() != studentId) {
            throw new BusinessException("Accès interdit à un cours d'un autre étudiant.", 403);
        }
        return course;
    }

    private StudyTask requireOwnedTask(int studentId, int taskId) {
        StudyTask task = taskDAO.findById(taskId)
                .orElseThrow(() -> new BusinessException("Tâche introuvable.", 404));
        if (task.getStudentId() != studentId) {
            throw new BusinessException("Accès interdit à une tâche d'un autre étudiant.", 403);
        }
        return task;
    }

    private Course validateCourse(int studentId, Course input) {
        if (input == null) {
            throw new BusinessException("Les données du cours sont obligatoires.");
        }
        String code = requireText(input.getCode(), "Le code du cours", 2, 30).toUpperCase(Locale.ROOT);
        String title = requireText(input.getTitle(), "L'intitulé du cours", 2, 150);
        if (input.getSemester() < 1 || input.getSemester() > 10) {
            throw new BusinessException("Le semestre du cours doit être compris entre 1 et 10.");
        }
        int credits = input.getCredits() == 0 ? 3 : input.getCredits();
        if (credits < 1 || credits > 30) {
            throw new BusinessException("Les crédits doivent être compris entre 1 et 30.");
        }
        Course c = new Course();
        c.setCode(code);
        c.setTitle(title);
        c.setSemester(input.getSemester());
        c.setCredits(credits);
        c.setStudentId(studentId);
        return c;
    }

    private StudyTask validateTask(int studentId, StudyTask input, boolean isUpdate) {
        if (input == null) {
            throw new BusinessException("Les données de la tâche sont obligatoires.");
        }
        String title = requireText(input.getTitle(), "Le titre de la tâche", 2, 150);
        String description = input.getDescription() == null ? "" : input.getDescription().trim();

        String dueDate = null;
        if (input.getDueDate() != null && !input.getDueDate().isBlank()) {
            try {
                dueDate = LocalDate.parse(input.getDueDate().trim()).toString();
            } catch (DateTimeParseException e) {
                throw new BusinessException("Format de date invalide (attendu : YYYY-MM-DD).");
            }
        }

        String priority = input.getPriority() == null || input.getPriority().isBlank()
                ? "MEDIUM"
                : requireEnum(input.getPriority(), ALLOWED_PRIORITIES, "Priorité");
        String status = input.getStatus() == null || input.getStatus().isBlank()
                ? (isUpdate ? "TODO" : "TODO")
                : requireEnum(input.getStatus(), ALLOWED_STATUSES, "Statut");

        Integer courseId = input.getCourseId();
        if (courseId != null) {
            if (courseId <= 0) {
                courseId = null;
            } else {
                requireOwnedCourse(studentId, courseId);
            }
        }

        StudyTask task = new StudyTask();
        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(dueDate);
        task.setPriority(priority);
        task.setStatus(status);
        task.setCourseId(courseId);
        task.setStudentId(studentId);
        return task;
    }

    private String requireText(String val, String label, int min, int max) {
        if (val == null || val.isBlank()) {
            throw new BusinessException(label + " est obligatoire.");
        }
        String trimmed = val.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new BusinessException(label + " doit contenir entre " + min + " et " + max + " caractères.");
        }
        return trimmed;
    }

    private String requireEnum(String val, Set<String> allowed, String label) {
        if (val == null || val.isBlank()) {
            throw new BusinessException(label + " est obligatoire.");
        }
        String upper = val.trim().toUpperCase(Locale.ROOT);
        if (!allowed.contains(upper)) {
            throw new BusinessException(label + " invalide. Valeurs autorisées : " + allowed);
        }
        return upper;
    }

    private String normalizeOptionalEnum(String val, Set<String> allowed, String label) {
        if (val == null || val.isBlank()) {
            return null;
        }
        return requireEnum(val, allowed, label);
    }
}
