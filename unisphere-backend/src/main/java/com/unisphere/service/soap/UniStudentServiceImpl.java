package com.unisphere.service.soap;

import com.unisphere.business.BusinessException;
import com.unisphere.business.StudentBusiness;
import com.unisphere.model.student.Student;
import jakarta.jws.WebService;

import java.util.List;
import java.util.function.Supplier;

/**
 * Implémentation du service SOAP UniStudent déployé sous /ws/students.
 */
@WebService(
        endpointInterface = "com.unisphere.service.soap.UniStudentService",
        serviceName = "UniStudentService",
        targetNamespace = "http://soap.service.unisphere.com/"
)
public class UniStudentServiceImpl implements UniStudentService {

    private final StudentBusiness studentBusiness;

    public UniStudentServiceImpl() {
        this(new StudentBusiness());
    }

    public UniStudentServiceImpl(StudentBusiness studentBusiness) {
        this.studentBusiness = studentBusiness;
    }

    @Override
    public Student addStudent(Student student, String password) throws UniStudentFault {
        return execute(() -> studentBusiness.addStudent(student, password));
    }

    @Override
    public Student getStudentById(int id) throws UniStudentFault {
        return execute(() -> studentBusiness.getStudentById(id));
    }

    @Override
    public Student getStudentByMatricule(String matricule) throws UniStudentFault {
        return execute(() -> studentBusiness.getStudentByMatricule(matricule));
    }

    @Override
    public List<Student> listStudents(boolean activeOnly) {
        return studentBusiness.listStudents(activeOnly);
    }

    @Override
    public Student updateStudent(Student student) throws UniStudentFault {
        return execute(() -> studentBusiness.updateStudent(student));
    }

    @Override
    public boolean deactivateStudent(int id) throws UniStudentFault {
        return execute(() -> studentBusiness.deactivateStudent(id));
    }

    private <T> T execute(Supplier<T> action) throws UniStudentFault {
        try {
            return action.get();
        } catch (BusinessException e) {
            throw new UniStudentFault(e.getMessage(), e.getStatusCode());
        }
    }
}
