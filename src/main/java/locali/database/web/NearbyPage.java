package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import locali.database.persistence.entity.Photo;
import locali.database.persistence.entity.Place;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/nearby")
@PermitAll
public class NearbyPage {

    private final Template nearbyTemplate;
    private final UserServices userServices;

    public NearbyPage(@Location("nearby.qute.html") Template nearbyTemplate, UserServices userServices) {
        this.nearbyTemplate = nearbyTemplate;
        this.userServices = userServices;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(
            @QueryParam("lat") String latStr,
            @QueryParam("lon") String lonStr,
            @QueryParam("radius") String radiusStr) {

        String username = userServices.getLoggedUsername();
        User user = (username != null) ? userServices.findByUsername(username) : null;

        List<Place> results = null;
        Double lat = null, lon = null;
        double radius = 2.0;
        String error = null;

        if (latStr != null && lonStr != null && !latStr.isBlank() && !lonStr.isBlank()) {
            try {
                lat = Double.parseDouble(latStr.trim());
                lon = Double.parseDouble(lonStr.trim());
                if (radiusStr != null && !radiusStr.isBlank()) {
                    radius = Double.parseDouble(radiusStr.trim());
                }
                results = userServices.findNearby(lat, lon, radius);
            } catch (NumberFormatException e) {
                error = "Coordinate non valide. Inserisci numeri decimali (es. 44.6471, 10.9252).";
            }
        }

        Map<Integer, List<Photo>> photosMap = new HashMap<>();
        if (results != null) {
            for (Place p : results) {
                photosMap.put(p.getId(), userServices.getPhotosByPlace(p.getId()));
            }
        }

        return nearbyTemplate
                .data("user", user)
                .data("username", username)
                .data("results", results)
                .data("photosMap", photosMap)
                .data("creatorNames", userServices.getMapUserNames())
                .data("avgRatingsMap", results != null ? userServices.getAverageRatingsMap(results) : new HashMap<>())
                .data("reviewCountsMap", results != null ? userServices.getReviewCountsMap(results) : new HashMap<>())
                .data("lat", lat)
                .data("lon", lon)
                .data("radius", radius)
                .data("searched", lat != null)
                .data("error", error != null ? error : "");
    }
}