package com.unisphere.service.rest;

import com.unisphere.business.StudentBusiness;
import com.unisphere.model.student.Student;
import com.unisphere.security.AuthFilter;
import com.unisphere.security.AuthenticatedStudent;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Passerelle REST sécurisée pour le profil personnel de l'étudiant connecté (/api/students/me).
 */
@Path("/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentProfileResource {

    private final StudentBusiness studentBusiness = new StudentBusiness();

    public static class UpdateProfilePayload {
        public String firstName;
        public String lastName;
        public String major;
        public String academicLevel;
        public int semester;
    }

    @GET
    @Path("/me")
    public Response getMyProfile(@Context ContainerRequestContext requestContext) {
        AuthenticatedStudent principal = AuthFilter.requireStudent(requestContext);
        return Response.ok(studentBusiness.getStudentById(principal.id())).build();
    }

    @PUT
    @Path("/me")
    public Response updateMyProfile(@Context ContainerRequestContext requestContext, UpdateProfilePayload payload) {
        AuthenticatedStudent principal = AuthFilter.requireStudent(requestContext);
        Student current = studentBusiness.getStudentById(principal.id());
        if (payload != null) {
            if (payload.firstName != null) current.setFirstName(payload.firstName);
            if (payload.lastName != null) current.setLastName(payload.lastName);
            if (payload.major != null) current.setMajor(payload.major);
            if (payload.academicLevel != null) current.setAcademicLevel(payload.academicLevel);
            if (payload.semester > 0) current.setSemester(payload.semester);
        }
        return Response.ok(studentBusiness.updateStudent(current)).build();
    }
}
