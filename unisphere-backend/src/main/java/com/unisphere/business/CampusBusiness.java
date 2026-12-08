package com.unisphere.business;

import com.unisphere.dao.CampusDAO;
import com.unisphere.dao.JdbcCampusDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.campus.CampusAnnouncement;
import com.unisphere.model.campus.CampusEvent;
import com.unisphere.model.campus.CampusServiceItem;
import com.unisphere.model.student.Student;

import java.util.List;

/**
 * Couche métier du module UniCampus (strictement orientée étudiant, aucune gestion ADMIN).
 */
public class CampusBusiness {

    private final CampusDAO campusDAO;
    private final StudentDAO studentDAO;

    public CampusBusiness() {
        this(new JdbcCampusDAO(), new JdbcStudentDAO());
    }

    public CampusBusiness(CampusDAO campusDAO, StudentDAO studentDAO) {
        this.campusDAO = campusDAO;
        this.studentDAO = studentDAO;
    }

    public List<CampusAnnouncement> listAnnouncements(int studentId) {
        requireActiveStudent(studentId);
        return campusDAO.findAllAnnouncements();
    }

    public List<CampusServiceItem> listServices(int studentId) {
        requireActiveStudent(studentId);
        return campusDAO.findAllServices();
    }

    public List<CampusEvent> listEvents(int studentId) {
        requireActiveStudent(studentId);
        return campusDAO.findAllEvents(studentId);
    }

    public CampusEvent registerForEvent(int studentId, int eventId) {
        requireActiveStudent(studentId);
        CampusEvent event = campusDAO.findEventById(eventId, studentId)
                .orElseThrow(() -> new BusinessException("Événement introuvable.", 404));
        if (event.registeredByMe()) {
            return event;
        }
        if (event.registeredCount() >= event.capacity()) {
            throw new BusinessException("Cet événement a atteint sa capacité maximale.", 409);
        }
        campusDAO.registerForEvent(eventId, studentId);
        return campusDAO.findEventById(eventId, studentId).orElse(event);
    }

    public CampusEvent unregisterFromEvent(int studentId, int eventId) {
        requireActiveStudent(studentId);
        campusDAO.findEventById(eventId, studentId)
                .orElseThrow(() -> new BusinessException("Événement introuvable.", 404));
        campusDAO.unregisterFromEvent(eventId, studentId);
        return campusDAO.findEventById(eventId, studentId)
                .orElseThrow(() -> new BusinessException("Événement introuvable.", 404));
    }

    private void requireActiveStudent(int studentId) {
        Student student = studentDAO.findStudentById(studentId)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable ou non autorisé.", 403));
        if (!student.isActive() || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new BusinessException("Accès réservé aux étudiants actifs.", 403);
        }
    }
}
