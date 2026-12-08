package com.unisphere.service.rest;

import com.unisphere.business.StudyBusiness;
import com.unisphere.model.study.Course;
import com.unisphere.model.study.StudyTask;
import com.unisphere.security.AuthFilter;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/**
 * Service REST Jersey du module UniStudy (/api/study/*).
 */
@Path("/study")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UniStudyResource {

    private final StudyBusiness studyBusiness = new StudyBusiness();

    @GET
    @Path("/dashboard")
    public Response getDashboard(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(studyBusiness.getDashboard(studentId)).build();
    }

    @GET
    @Path("/courses")
    public Response listCourses(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(studyBusiness.listCourses(studentId)).build();
    }

    @POST
    @Path("/courses")
    public Response createCourse(@Context ContainerRequestContext ctx, Course course) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        Course created = studyBusiness.createCourse(studentId, course);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/courses/{id}")
    public Response updateCourse(@Context ContainerRequestContext ctx, @PathParam("id") int id, Course course) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(studyBusiness.updateCourse(studentId, id, course)).build();
    }

    @DELETE
    @Path("/courses/{id}")
    public Response deleteCourse(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        studyBusiness.deleteCourse(studentId, id);
        return Response.noContent().build();
    }

    @GET
    @Path("/tasks")
    public Response listTasks(
            @Context ContainerRequestContext ctx,
            @QueryParam("status") String status,
            @QueryParam("priority") String priority,
            @QueryParam("courseId") Integer courseId
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(studyBusiness.listTasks(studentId, status, priority, courseId)).build();
    }

    @POST
    @Path("/tasks")
    public Response createTask(@Context ContainerRequestContext ctx, StudyTask task) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        StudyTask created = studyBusiness.createTask(studentId, task);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/tasks/{id}")
    public Response updateTask(@Context ContainerRequestContext ctx, @PathParam("id") int id, StudyTask task) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(studyBusiness.updateTask(studentId, id, task)).build();
    }

    @PUT
    @Path("/tasks/{id}/status")
    public Response updateTaskStatus(
            @Context ContainerRequestContext ctx,
            @PathParam("id") int id,
            Map<String, String> payload
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        String status = payload == null ? null : payload.get("status");
        return Response.ok(studyBusiness.updateTaskStatus(studentId, id, status)).build();
    }

    @DELETE
    @Path("/tasks/{id}")
    public Response deleteTask(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        studyBusiness.deleteTask(studentId, id);
        return Response.noContent().build();
    }
}
