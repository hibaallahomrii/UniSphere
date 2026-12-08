package com.unisphere.service.rest;

import com.unisphere.business.SkillsBusiness;
import com.unisphere.model.skills.SkillExchange;
import com.unisphere.model.skills.StudentSkill;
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

/**
 * Service REST Jersey du module UniSkills (/api/skills/*).
 */
@Path("/skills")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UniSkillsResource {

    private final SkillsBusiness skillsBusiness = new SkillsBusiness();

    public static class ExchangePayload {
        public int providerId;
        public String offeredSkill;
        public String requestedSkill;
        public String message;
        public String proposedSchedule;
    }

    public static class StatusPayload {
        public String status;
    }

    public static class ReviewPayload {
        public Integer rating;
        public String review;
    }

    @GET
    public Response listSkills(
            @Context ContainerRequestContext ctx,
            @QueryParam("category") String category,
            @QueryParam("direction") String direction,
            @QueryParam("level") String level,
            @QueryParam("availability") String availability,
            @QueryParam("q") String query
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(skillsBusiness.listSkills(studentId, category, direction, level, availability, query)).build();
    }

    @GET
    @Path("/mine")
    public Response listMySkills(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(skillsBusiness.listMySkills(studentId)).build();
    }

    @GET
    @Path("/students/{id}")
    public Response getPeerProfile(@Context ContainerRequestContext ctx, @PathParam("id") int targetId) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(skillsBusiness.getPeerProfile(studentId, targetId)).build();
    }

    @POST
    public Response createSkill(@Context ContainerRequestContext ctx, StudentSkill skill) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        StudentSkill created = skillsBusiness.createSkill(studentId, skill);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteSkill(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        skillsBusiness.deleteSkill(studentId, id);
        return Response.noContent().build();
    }

    @GET
    @Path("/exchanges")
    public Response listMyExchanges(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(skillsBusiness.listMyExchanges(studentId)).build();
    }

    @POST
    @Path("/exchanges")
    public Response createExchange(@Context ContainerRequestContext ctx, ExchangePayload payload) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        if (payload == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(java.util.Map.of("error", "Le corps de la demande d'échange est obligatoire.", "status", 400))
                    .build();
        }
        SkillExchange created = skillsBusiness.createExchange(
                studentId,
                payload.providerId,
                payload.offeredSkill,
                payload.requestedSkill,
                payload.message,
                payload.proposedSchedule
        );
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/exchanges/{id}/status")
    public Response updateExchangeStatus(
            @Context ContainerRequestContext ctx,
            @PathParam("id") int id,
            StatusPayload payload
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        String status = payload == null ? null : payload.status;
        return Response.ok(skillsBusiness.updateExchangeStatus(studentId, id, status)).build();
    }

    @POST
    @Path("/exchanges/{id}/review")
    public Response reviewExchange(
            @Context ContainerRequestContext ctx,
            @PathParam("id") int id,
            ReviewPayload payload
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        Integer rating = payload == null ? null : payload.rating;
        String review = payload == null ? null : payload.review;
        return Response.ok(skillsBusiness.reviewExchange(studentId, id, rating, review)).build();
    }
}
