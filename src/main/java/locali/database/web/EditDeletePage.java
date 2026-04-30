package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import locali.database.persistence.entity.Category;
import locali.database.persistence.entity.Photo;
import locali.database.persistence.entity.Place;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

import java.net.URI;
import java.util.List;

@Path("/place")
@RolesAllowed({"user", "admin"})
public class EditDeletePage {

    private final Template editTemplate;
    private final Template deleteTemplate;
    private final UserServices userServices;

    public EditDeletePage(
            @Location("edit.qute.html") Template editTemplate,
            @Location("delete.qute.html") Template deleteTemplate,
            UserServices userServices) {
        this.editTemplate = editTemplate;
        this.deleteTemplate = deleteTemplate;
        this.userServices = userServices;
    }

    @GET
    @Path("/edit/{id}")
    @Produces(MediaType.TEXT_HTML)
    public Response editForm(@PathParam("id") Integer id) {
        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);
        Place place = userServices.findPlaceById(id);

        if (place == null) return Response.status(Response.Status.NOT_FOUND).build();
        boolean isAdmin = "admin".equals(user.getRole());
        if (!isAdmin && place.getIduser() != user.getId())
            return Response.status(Response.Status.FORBIDDEN).build();

        List<Category> allCategories = userServices.getCategories();
        List<Integer> selectedCategoryIds = userServices.getCategoryIdsByPlace(id);
        List<Photo> photos = userServices.getPhotosByPlace(id);

        return Response.ok(editTemplate
                .data("user", user)
                .data("username", username)
                .data("place", place)
                .data("allCategories", allCategories)
                .data("selectedCategoryIds", selectedCategoryIds)
                .data("photos", photos)
                .data("msg", "")).build();
    }

    @POST
    @Path("/edit/{id}")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response doEdit(
            @PathParam("id") Integer id,
            @FormParam("name") String name,
            @FormParam("address") String address,
            @FormParam("city") String city,
            @FormParam("latitude") String latStr,
            @FormParam("longitude") String lonStr,
            @FormParam("categories") List<String> categoryIds,
            @FormParam("newPhotos") List<String> newPhotoPaths,
            @FormParam("deletePhoto") List<String> deletePhotoIds) {

        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);
        Place place = userServices.findPlaceById(id);

        if (place == null) return Response.status(Response.Status.NOT_FOUND).build();
        boolean isAdmin = "admin".equals(user.getRole());
        if (!isAdmin && place.getIduser() != user.getId())
            return Response.status(Response.Status.FORBIDDEN).build();

        Double latitude = null;
        Double longitude = null;
        try {
            if (latStr != null && !latStr.isBlank()) latitude = Double.parseDouble(latStr);
            if (lonStr != null && !lonStr.isBlank()) longitude = Double.parseDouble(lonStr);
        } catch (NumberFormatException ignored) {}

        String result = userServices.updatePlace(id, name, address, city, latitude, longitude);
        if (!result.equals("SUCCESS")) {
            return Response.ok(editTemplate
                    .data("user", user)
                    .data("username", username)
                    .data("place", place)
                    .data("allCategories", userServices.getCategories())
                    .data("selectedCategoryIds", userServices.getCategoryIdsByPlace(id))
                    .data("photos", userServices.getPhotosByPlace(id))
                    .data("msg", result)).build();
        }

        userServices.deleteAllCategoriesForPlace(id);
        if (categoryIds != null) {
            for (String catId : categoryIds) {
                try { userServices.addPlaceCategory(id, Integer.parseInt(catId)); }
                catch (NumberFormatException ignored) {}
            }
        }

        if (deletePhotoIds != null) {
            for (String pid : deletePhotoIds) {
                try { userServices.deletePhoto(Integer.parseInt(pid)); }
                catch (NumberFormatException ignored) {}
            }
        }

        if (newPhotoPaths != null) {
            for (String path : newPhotoPaths) {
                if (path != null) {
                    for (String line : path.split("\\r?\\n")) {
                        userServices.addPhoto(id, line.trim());
                    }
                }
            }
        }

        return Response.seeOther(URI.create("/search")).build();
    }

    @GET
    @Path("/delete/{id}")
    @Produces(MediaType.TEXT_HTML)
    public Response deleteForm(@PathParam("id") Integer id) {
        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);
        Place place = userServices.findPlaceById(id);

        if (place == null) return Response.status(Response.Status.NOT_FOUND).build();
        boolean isAdmin = "admin".equals(user.getRole());
        if (!isAdmin && place.getIduser() != user.getId())
            return Response.status(Response.Status.FORBIDDEN).build();

        return Response.ok(deleteTemplate
                .data("user", user)
                .data("username", username)
                .data("place", place)).build();
    }

    @POST
    @Path("/delete/{id}")
    @Produces(MediaType.TEXT_HTML)
    public Response doDelete(@PathParam("id") Integer id) {
        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);
        Place place = userServices.findPlaceById(id);

        if (place == null) return Response.status(Response.Status.NOT_FOUND).build();
        boolean isAdmin = "admin".equals(user.getRole());
        if (!isAdmin && place.getIduser() != user.getId())
            return Response.status(Response.Status.FORBIDDEN).build();

        userServices.deletePlace(id);
        return Response.seeOther(URI.create("/search")).build();
    }
}