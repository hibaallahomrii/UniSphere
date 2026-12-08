package com.unisphere.service.rest;

import com.unisphere.business.AuthBusiness;
import com.unisphere.business.StudentBusiness;
import com.unisphere.model.student.Student;
import com.unisphere.security.AuthFilter;
import com.unisphere.security.AuthenticatedStudent;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoints REST d'authentification étudiante (/api/auth/*).
 */
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private final AuthBusiness authBusiness = new AuthBusiness();
    private final StudentBusiness studentBusiness = new StudentBusiness();

    public static class RegisterPayload {
        public String matricule;
        public String firstName;
        public String lastName;
        public String email;
        public String password;
        public String major;
        public String academicLevel;
        public int semester;
        public String role;
    }

    public static class LoginPayload {
        public String email;
        public String password;
    }

    @POST
    @Path("/register")
    public Response register(RegisterPayload payload) {
        Student student = new Student();
        if (payload != null) {
            student.setMatricule(payload.matricule);
            student.setFirstName(payload.firstName);
            student.setLastName(payload.lastName);
            student.setEmail(payload.email);
            student.setMajor(payload.major);
            student.setAcademicLevel(payload.academicLevel);
            student.setSemester(payload.semester);
            student.setRole(payload.role);
        }
        AuthBusiness.AuthResult result = authBusiness.register(student, payload == null ? null : payload.password);
        return Response.status(Response.Status.CREATED).entity(toAuthBody(result)).build();
    }

    @POST
    @Path("/login")
    public Response login(LoginPayload payload) {
        AuthBusiness.AuthResult result = authBusiness.login(
                payload == null ? null : payload.email,
                payload == null ? null : payload.password
        );
        return Response.ok(toAuthBody(result)).build();
    }

    @GET
    @Path("/me")
    public Response me(@Context ContainerRequestContext requestContext) {
        AuthenticatedStudent principal = AuthFilter.requireStudent(requestContext);
        Student student = studentBusiness.getStudentById(principal.id());
        return Response.ok(student).build();
    }

    private Map<String, Object> toAuthBody(AuthBusiness.AuthResult result) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("token", result.token());
        body.put("student", result.student());
        return body;
    }
}
