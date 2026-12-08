package com.unisphere.service.rest;

import com.unisphere.business.ResourceBusiness;
import com.unisphere.model.resources.PedagogicalResource;
import com.unisphere.model.resources.XPathQueryRequest;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service REST Jersey du module UniResources (/api/resources/*)
 * incluant l'export XML, la validation XSD et la recherche XPath.
 */
@Path("/resources")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UniResourcesResource {

    private final ResourceBusiness resourceBusiness = new ResourceBusiness();

    @GET
    public Response listResources(
            @Context ContainerRequestContext ctx,
            @QueryParam("type") String type,
            @QueryParam("subject") String subject,
            @QueryParam("semester") Integer semester,
            @QueryParam("q") String query
    ) {
        AuthFilter.requireStudent(ctx);
        return Response.ok(resourceBusiness.searchResources(type, subject, semester, query)).build();
    }

    @GET
    @Path("/{id}")
    public Response getResource(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        AuthFilter.requireStudent(ctx);
        return Response.ok(resourceBusiness.getById(id)).build();
    }

    @POST
    public Response createResource(@Context ContainerRequestContext ctx, PedagogicalResource resource) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        PedagogicalResource created = resourceBusiness.createResource(studentId, resource);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateResource(
            @Context ContainerRequestContext ctx,
            @PathParam("id") int id,
            PedagogicalResource resource
    ) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        return Response.ok(resourceBusiness.updateResource(studentId, id, resource)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteResource(@Context ContainerRequestContext ctx, @PathParam("id") int id) {
        int studentId = AuthFilter.requireStudent(ctx).id();
        resourceBusiness.deleteResource(studentId, id);
        return Response.noContent().build();
    }

    @GET
    @Path("/export-xml")
    public Response exportXml(@Context ContainerRequestContext ctx) {
        AuthFilter.requireStudent(ctx);
        String xml = resourceBusiness.exportCatalogXml();
        return Response.ok(Map.of("xml", xml)).build();
    }

    @POST
    @Path("/validate-xml")
    public Response validateXml(@Context ContainerRequestContext ctx, XPathQueryRequest request) {
        AuthFilter.requireStudent(ctx);
        String xml = request == null ? null : request.getXml();
        List<String> errors = resourceBusiness.validateCatalogXml(xml);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        return Response.ok(result).build();
    }

    @POST
    @Path("/xpath")
    public Response queryXPath(@Context ContainerRequestContext ctx, XPathQueryRequest request) {
        AuthFilter.requireStudent(ctx);
        String xml = request == null ? null : request.getXml();
        String expression = request == null ? null : request.getExpression();
        List<String> matches = resourceBusiness.searchByXPath(xml, expression);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("expression", expression);
        response.put("results", matches);
        response.put("count", matches.size());
        return Response.ok(response).build();
    }
}
