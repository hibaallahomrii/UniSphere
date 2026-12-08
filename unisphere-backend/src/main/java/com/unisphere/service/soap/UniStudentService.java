package com.unisphere.service.soap;

import com.unisphere.model.student.Student;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Contrat SOAP du module UniStudent (/ws/students?wsdl).
 * Expose uniquement les opérations de gestion des comptes étudiants (hors ADMIN)
 * et ne retourne jamais le champ password_hash.
 */
@WebService(targetNamespace = "http://soap.service.unisphere.com/")
public interface UniStudentService {

    @WebMethod
    @WebResult(name = "student")
    Student addStudent(
            @WebParam(name = "student") Student student,
            @WebParam(name = "password") String password
    ) throws UniStudentFault;

    @WebMethod
    @WebResult(name = "student")
    Student getStudentById(@WebParam(name = "id") int id) throws UniStudentFault;

    @WebMethod
    @WebResult(name = "student")
    Student getStudentByMatricule(@WebParam(name = "matricule") String matricule) throws UniStudentFault;

    @WebMethod
    @WebResult(name = "students")
    List<Student> listStudents(@WebParam(name = "activeOnly") boolean activeOnly);

    @WebMethod
    @WebResult(name = "student")
    Student updateStudent(@WebParam(name = "student") Student student) throws UniStudentFault;

    @WebMethod
    @WebResult(name = "deactivated")
    boolean deactivateStudent(@WebParam(name = "id") int id) throws UniStudentFault;
}
