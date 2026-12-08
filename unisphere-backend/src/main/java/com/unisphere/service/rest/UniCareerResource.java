package com.unisphere.service.rest;

import com.unisphere.business.CareerBusiness;
import com.unisphere.model.career.JobApplication;
import com.unisphere.security.AuthFilter;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Service REST Jersey du module UniCareer (/api/career/*).
 */
@Path("/career")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UniCareerResource {

    private final CareerBusiness careerBusiness = new CareerBusiness();

    public static class ApplyPayload {
        public int offerId;
        public String motivationNote;
    }

    @GET
    @Path("/offers")
    public Response listOffers(
            @Context ContainerRequestContext ctx,
            @QueryParam("type") String type,
            @QueryParam("category") String category,
            @QueryParam("domain") String domain,
            @QueryParam("city") String city,
            @QueryParam("level") String level,
            @QueryParam("company") String company,
            @QueryParam("status") String status,
            @QueryParam("q") String query,
            @QueryParam("sort") String sort
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(careerBusiness.listOffers(
                studentId, type, category, domain, city, level, company, status, query, sort
        )).build();
    }

    @GET
    @Path("/applications")
    public Response listMyApplications(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(careerBusiness.listMyApplications(studentId)).build();
    }

    @POST
    @Path("/apply")
    public Response apply(@Context ContainerRequestContext ctx, ApplyPayload payload) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        int offerId = payload == null ? 0 : payload.offerId;
        String note = payload == null ? null : payload.motivationNote;
        JobApplication created = careerBusiness.apply(studentId, offerId, note);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @DELETE
    @Path("/applications/{id}")
    public Response withdrawApplication(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        careerBusiness.withdrawApplication(studentId, id);
        return Response.noContent().build();
    }
}
