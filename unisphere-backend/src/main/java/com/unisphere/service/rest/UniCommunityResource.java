package com.unisphere.service.rest;

import com.unisphere.business.CommunityBusiness;
import com.unisphere.model.community.CommunityPost;
import com.unisphere.model.community.CommunityReply;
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
 * Service REST Jersey du module UniCommunity (/api/community/*).
 */
@Path("/community")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UniCommunityResource {

    private final CommunityBusiness communityBusiness = new CommunityBusiness();

    @GET
    @Path("/posts")
    public Response listPosts(
            @Context ContainerRequestContext ctx,
            @QueryParam("category") String category,
            @QueryParam("q") String query
    ) {
        AuthFilter.requireStudent(ctx);
        return Response.ok(communityBusiness.listPosts(category, query)).build();
    }

    @GET
    @Path("/posts/{id}")
    public Response getPost(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        AuthFilter.requireStudent(ctx);
        return Response.ok(communityBusiness.getPostWithReplies(id)).build();
    }

    @POST
    @Path("/posts")
    public Response createPost(@Context ContainerRequestContext ctx, CommunityPost post) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        CommunityPost created = communityBusiness.createPost(studentId, post);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @POST
    @Path("/posts/{id}/replies")
    public Response addReply(
            @Context ContainerRequestContext ctx,
            @PathParam("id") int id,
            Map<String, String> payload
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        String content = payload == null ? null : payload.get("content");
        CommunityReply created = communityBusiness.addReply(studentId, id, content);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @POST
    @Path("/posts/{id}/vote")
    public Response toggleVote(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        int votesCount = communityBusiness.toggleVote(studentId, id);
        return Response.ok(Map.of("postId", id, "votesCount", votesCount)).build();
    }

    @PUT
    @Path("/posts/{id}/resolve")
    public Response resolvePost(
            @Context ContainerRequestContext ctx,
            @PathParam("id") int id,
            Map<String, Boolean> payload
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        boolean resolved = payload == null || !Boolean.FALSE.equals(payload.get("resolved"));
        return Response.ok(communityBusiness.markResolved(studentId, id, resolved)).build();
    }

    @DELETE
    @Path("/posts/{id}")
    public Response deletePost(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        communityBusiness.deletePost(studentId, id);
        return Response.noContent().build();
    }
}
