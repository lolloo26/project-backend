package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import locali.database.persistence.entity.Photo;
import locali.database.persistence.entity.Place;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/search")
public class SearchPage {

    private final Template searchTemplate;
    private final UserServices userServices;

    public SearchPage(@Location("search.qute.html") Template searchTemplate, UserServices userServices) {
        this.searchTemplate = searchTemplate;
        this.userServices = userServices;
    }

    @GET
    @PermitAll
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@QueryParam("query") String query) {
        String username = userServices.getLoggedUsername();
        User user = (username != null) ? userServices.findByUsername(username) : null;

        List<Place> results = userServices.searchPlaces(query);

        Map<Integer, List<Photo>> photosMap = new HashMap<>();
        for (Place p : results) {
            photosMap.put(p.getId(), userServices.getPhotosByPlace(p.getId()));
        }

        return searchTemplate
                .data("places", results)
                .data("username", username)
                .data("user", user)
                .data("creatorNames", userServices.getMapUserNames())
                .data("photosMap", photosMap)
                .data("avgRatingsMap", userServices.getAverageRatingsMap(results))
                .data("reviewCountsMap", userServices.getReviewCountsMap(results))
                .data("query", query != null ? query : "")
                .data("total", results.size());
    }
}