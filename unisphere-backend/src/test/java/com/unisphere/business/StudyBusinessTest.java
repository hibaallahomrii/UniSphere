package com.unisphere.business;

import com.unisphere.dao.CourseDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.dao.StudyTaskDAO;
import com.unisphere.model.student.Student;
import com.unisphere.model.study.Course;
import com.unisphere.model.study.StudyDashboard;
import com.unisphere.model.study.StudyTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudyBusinessTest {

    private StudyBusiness studyBusiness;

    @BeforeEach
    void setUp() {
        InMemoryCourseDAO courseDAO = new InMemoryCourseDAO();
        InMemoryTaskDAO taskDAO = new InMemoryTaskDAO();
        InMemoryStudentDAO studentDAO = new InMemoryStudentDAO();
        studentDAO.put(1, "STUDENT", true);
        studentDAO.put(2, "STUDENT", true);
        studentDAO.put(99, "ADMIN", true);
        studyBusiness = new StudyBusiness(courseDAO, taskDAO, studentDAO);
    }

    @Test
    void shouldManageCoursesTasksAndDashboardWithStrictOwnership() {
        Course courseInput = new Course();
        courseInput.setCode("SOA-301");
        courseInput.setTitle("Architecture Orientée Services");
        courseInput.setSemester(5);
        courseInput.setCredits(4);

        Course createdCourse = studyBusiness.createCourse(1, courseInput);
        assertEquals(1, studyBusiness.listCourses(1).size());

        // Étudiant 2 ne peut pas modifier/supprimer le cours de l'étudiant 1
        assertThrows(BusinessException.class, () -> studyBusiness.updateCourse(2, createdCourse.getId(), courseInput));
        assertThrows(BusinessException.class, () -> studyBusiness.deleteCourse(2, createdCourse.getId()));

        StudyTask taskInput = new StudyTask();
        taskInput.setTitle("Préparer démo REST Jersey");
        taskInput.setDueDate("2026-12-20");
        taskInput.setPriority("HIGH");
        taskInput.setCourseId(createdCourse.getId());

        StudyTask createdTask = studyBusiness.createTask(1, taskInput);
        assertEquals("TODO", createdTask.getStatus());

        // Étudiant 2 ne peut pas lier une tâche au cours de l'étudiant 1
        assertThrows(BusinessException.class, () -> studyBusiness.createTask(2, taskInput));

        studyBusiness.updateTaskStatus(1, createdTask.getId(), "DONE");
        StudyDashboard dashboard = studyBusiness.getDashboard(1);
        assertEquals(1, dashboard.totalCourses());
        assertEquals(1, dashboard.totalTasks());
        assertEquals(1, dashboard.doneCount());
        assertEquals(100, dashboard.completionRate());

        // Un ADMIN est rejeté
        assertThrows(BusinessException.class, () -> studyBusiness.listCourses(99));

        // Mise à jour cours + tâche + filtres + validation date
        Course courseUpdate = new Course();
        courseUpdate.setCode("SOA-302");
        courseUpdate.setTitle("SOA & Microservices");
        courseUpdate.setSemester(5);
        courseUpdate.setCredits(5);
        Course updatedCourse = studyBusiness.updateCourse(1, createdCourse.getId(), courseUpdate);
        assertEquals("SOA-302", updatedCourse.getCode());

        StudyTask taskUpdate = new StudyTask();
        taskUpdate.setTitle("Finaliser tests REST");
        taskUpdate.setDueDate("2026-12-21");
        taskUpdate.setPriority("MEDIUM");
        taskUpdate.setStatus("IN_PROGRESS");
        taskUpdate.setCourseId(createdCourse.getId());
        StudyTask updatedTask = studyBusiness.updateTask(1, createdTask.getId(), taskUpdate);
        assertEquals("MEDIUM", updatedTask.getPriority());
        assertEquals(1, studyBusiness.listTasks(1, "IN_PROGRESS", "MEDIUM", createdCourse.getId()).size());
        assertEquals(0, studyBusiness.listTasks(1, "DONE", "HIGH", null).size());

        StudyTask badDate = new StudyTask();
        badDate.setTitle("Tâche date invalide");
        badDate.setDueDate("20-12-2026");
        assertThrows(BusinessException.class, () -> studyBusiness.createTask(1, badDate));
    }

    private static final class InMemoryCourseDAO implements CourseDAO {
        private final Map<Integer, Course> data = new LinkedHashMap<>();
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override public Course create(Course c) {
            int id = seq.getAndIncrement();
            Course copy = new Course(id, c.getCode(), c.getTitle(), c.getSemester(), c.getCredits(), c.getStudentId(), null);
            data.put(id, copy);
            return copy;
        }
        @Override public Optional<Course> findById(int id) { return Optional.ofNullable(data.get(id)); }
        @Override public List<Course> findByStudentId(int studentId) {
            return data.values().stream().filter(c -> c.getStudentId() == studentId).toList();
        }
        @Override public boolean update(Course c) { data.put(c.getId(), c); return true; }
        @Override public boolean delete(int id) { return data.remove(id) != null; }
    }

    private static final class InMemoryTaskDAO implements StudyTaskDAO {
        private final Map<Integer, StudyTask> data = new LinkedHashMap<>();
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override public StudyTask create(StudyTask t) {
            int id = seq.getAndIncrement();
            StudyTask copy = new StudyTask(id, t.getTitle(), t.getDescription(), t.getDueDate(),
                    t.getPriority(), t.getStatus(), t.getCourseId(), t.getStudentId(), null, null);
            data.put(id, copy);
            return copy;
        }
        @Override public Optional<StudyTask> findById(int id) { return Optional.ofNullable(data.get(id)); }
        @Override public List<StudyTask> findByStudentId(int studentId, String s, String p, Integer cId) {
            return data.values().stream()
                    .filter(t -> t.getStudentId() == studentId)
                    .filter(t -> s == null || s.equals(t.getStatus()))
                    .filter(t -> p == null || p.equals(t.getPriority()))
                    .filter(t -> cId == null || cId.equals(t.getCourseId()))
                    .toList();
        }
        @Override public boolean update(StudyTask t) { data.put(t.getId(), t); return true; }
        @Override public boolean updateStatus(int id, int studentId, String status) {
            StudyTask t = data.get(id);
            if (t == null || t.getStudentId() != studentId) return false;
            t.setStatus(status);
            return true;
        }
        @Override public boolean delete(int id) { return data.remove(id) != null; }
    }

    private static final class InMemoryStudentDAO implements StudentDAO {
        private final Map<Integer, Student> map = new LinkedHashMap<>();
        void put(int id, String role, boolean active) {
            map.put(id, new Student(id, "UNI-2026-00" + id, "Test", "User", "u" + id + "@edu", "GL", "ING3", 5, role, active, null, null));
        }
        @Override public Student create(Student s, String p) { return s; }
        @Override public Optional<Student> findStudentById(int id) {
            Student s = map.get(id);
            return s != null && "STUDENT".equals(s.getRole()) ? Optional.of(s) : Optional.empty();
        }
        @Override public Optional<Student> findStudentByMatricule(String m) { return Optional.empty(); }
        @Override public List<Student> findAllStudents(boolean a) { return List.of(); }
        @Override public boolean updateStudent(Student s) { return false; }
        @Override public boolean deactivateStudent(int id) { return false; }
        @Override public boolean existsByMatricule(String m, Integer ex) { return false; }
        @Override public boolean existsByEmail(String e, Integer ex) { return false; }
    }
}
