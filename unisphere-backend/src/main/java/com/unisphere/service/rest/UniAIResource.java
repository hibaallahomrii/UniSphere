package com.unisphere.service.rest;

import com.unisphere.business.UniAIBusiness;
import com.unisphere.security.AuthFilter;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/**
 * Service REST Jersey du module d'assistance intelligente (/api/ai/*).
 */
@Path("/ai")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UniAIResource {

    private final UniAIBusiness uniAIBusiness = new UniAIBusiness();

    public static class ContextualPayload {
        public String module;
        public String contextSummary;
        public String prompt;
    }

    @GET
    @Path("/recommendations")
    public Response getRecommendations(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(uniAIBusiness.getRecommendations(studentId)).build();
    }

    @GET
    @Path("/study-plan")
    public Response getStudyPlan(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(uniAIBusiness.buildStudyPlan(studentId)).build();
    }

    @POST
    @Path("/ask")
    public Response askAssistant(@Context ContainerRequestContext ctx, Map<String, String> payload) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        String question = payload == null ? null : payload.get("question");
        return Response.ok(uniAIBusiness.askAssistant(studentId, question)).build();
    }

    @GET
    @Path("/status")
    public Response getStatus(@Context ContainerRequestContext ctx) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(uniAIBusiness.getAiStatus(studentId)).build();
    }

    @POST
    @Path("/contextual")
    public Response askContextual(@Context ContainerRequestContext ctx, ContextualPayload payload) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        String module = payload == null ? null : payload.module;
        String contextSummary = payload == null ? null : payload.contextSummary;
        String prompt = payload == null ? null : payload.prompt;
        return Response.ok(uniAIBusiness.askContextualAssistant(studentId, module, contextSummary, prompt)).build();
    }
}
