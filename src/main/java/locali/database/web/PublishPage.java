package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import locali.database.persistence.entity.Category;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

import java.net.URI;
import java.util.List;

@Path("/publish")
public class PublishPage {

    private final Template publishTemplate;
    private final UserServices userServices;

    public PublishPage(@Location("publish.qute.html") Template publishTemplate, UserServices userServices) {
        this.publishTemplate = publishTemplate;
        this.userServices = userServices;
    }

    @GET
    @PermitAll
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        String username = userServices.getLoggedUsername();
        User user = (username != null) ? userServices.findByUsername(username) : null;
        List<Category> categories = userServices.getCategories();
        return publishTemplate
                .data("user", user)
                .data("username", username)
                .data("categories", categories)
                .data("msg", "");
    }

    @POST
    @RolesAllowed({"user", "admin"})
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response create(
            @FormParam("name") String name,
            @FormParam("address") String address,
            @FormParam("city") String city,
            @FormParam("latitude") String latStr,
            @FormParam("longitude") String lonStr,
            @FormParam("categories") List<String> categoryIds,
            @FormParam("photos") List<String> photoPaths) {

        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);

        Double latitude = null;
        Double longitude = null;
        try {
            if (latStr != null && !latStr.isBlank()) latitude = Double.parseDouble(latStr);
            if (lonStr != null && !lonStr.isBlank()) longitude = Double.parseDouble(lonStr);
        } catch (NumberFormatException ignored) {}

        String result = userServices.createPlace(name, address, city, user.getId(), latitude, longitude);
        if (!result.equals("SUCCESS")) {
            return Response.ok(publishTemplate
                    .data("user", user)
                    .data("username", username)
                    .data("categories", userServices.getCategories())
                    .data("msg", result)).build();
        }

        Integer placeId = userServices.getLastPlaceIdForUser(user.getId());
        if (placeId != null) {
            if (categoryIds != null) {
                for (String catId : categoryIds) {
                    try { userServices.addPlaceCategory(placeId, Integer.parseInt(catId)); }
                    catch (NumberFormatException ignored) {}
                }
            }
            if (photoPaths != null) {
                for (String path : photoPaths) {
                    if (path != null) {
                        for (String line : path.split("\\r?\\n")) {
                            userServices.addPhoto(placeId, line.trim());
                        }
                    }
                }
            }
        }

        return Response.seeOther(URI.create("/")).build();
    }
}