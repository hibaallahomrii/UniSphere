package com.unisphere.service.rest;

import com.unisphere.business.CampusBusiness;
import com.unisphere.security.AuthFilter;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Service REST Jersey du module UniCampus (/api/campus/*).
 */
@Path("/campus")
@Produces(MediaType.APPLICATION_JSON)
public class UniCampusResource {

    private final CampusBusiness campusBusiness = new CampusBusiness();

    @GET
    @Path("/announcements")
    public Response listAnnouncements(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(campusBusiness.listAnnouncements(studentId)).build();
    }

    @GET
    @Path("/services")
    public Response listServices(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(campusBusiness.listServices(studentId)).build();
    }

    @GET
    @Path("/events")
    public Response listEvents(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(campusBusiness.listEvents(studentId)).build();
    }

    @POST
    @Path("/events/{id}/register")
    public Response registerForEvent(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(campusBusiness.registerForEvent(studentId, id)).build();
    }

    @DELETE
    @Path("/events/{id}/register")
    public Response unregisterFromEvent(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(campusBusiness.unregisterFromEvent(studentId, id)).build();
    }
}
