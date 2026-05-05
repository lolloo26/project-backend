package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import locali.database.persistence.entity.Photo;
import locali.database.persistence.entity.Place;
import locali.database.persistence.entity.Review;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Path("/reviews")
public class ReviewPage {

    private final Template reviewsTemplate;
    private final UserServices userServices;

    public ReviewPage(@Location("review.qute.html") Template reviewsTemplate, UserServices userServices) {
        this.reviewsTemplate = reviewsTemplate;
        this.userServices = userServices;
    }

    @GET
    @Path("/{placeId}")
    @PermitAll
    @Produces(MediaType.TEXT_HTML)
    public Response get(@PathParam("placeId") Integer placeId, @QueryParam("msg") String msg) {
        String username = userServices.getLoggedUsername();
        User user = (username != null) ? userServices.findByUsername(username) : null;

        Place place = userServices.findPlaceById(placeId);
        if (place == null) return Response.status(Response.Status.NOT_FOUND).build();

        Map<Integer, String> creatorNames = userServices.getMapUserNames();
        List<Review> reviews = userServices.getReviewsByPlace(placeId);
        List<Photo> photos = userServices.getPhotosByPlace(placeId);
        double avgRating = userServices.getAverageRating(placeId);
        long reviewCount = userServices.getReviewCount(placeId);

        boolean isOwner = user != null && user.getId() == place.getIduser();
        boolean alreadyReviewed = user != null && userServices.hasReviewedPlace(user.getId(), placeId);

        return Response.ok(reviewsTemplate
                .data("user", user)
                .data("username", username)
                .data("place", place)
                .data("creatorName", creatorNames.get(place.getIduser()))
                .data("reviews", reviews)
                .data("photos", photos)
                .data("avgRating", avgRating)
                .data("reviewCount", reviewCount)
                .data("isOwner", isOwner)
                .data("alreadyReviewed", alreadyReviewed)
                .data("msg", msg != null ? msg : "")).build();
    }

    @POST
    @Path("/{placeId}")
    @RolesAllowed({"user", "admin"})
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response post(
            @PathParam("placeId") Integer placeId,
            @FormParam("description") String description,
            @FormParam("rating") int rating) {

        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);

        Place place = userServices.findPlaceById(placeId);
        if (place == null) return Response.status(Response.Status.NOT_FOUND).build();

        if (user.getId() == place.getIduser()) {
            return Response.seeOther(URI.create("/reviews/" + placeId + "?msg=Non+puoi+recensire+il+tuo+locale")).build();
        }

        String result = userServices.addReview(placeId, user.getId(), description, rating);
        if (!result.equals("SUCCESS")) {
            return Response.seeOther(URI.create("/reviews/" + placeId + "?msg=" + result.replace(" ", "+"))).build();
        }

        return Response.seeOther(URI.create("/reviews/" + placeId + "?msg=Recensione+inviata+e+in+attesa+di+approvazione")).build();
    }

    @POST
    @Path("/{placeId}/delete/{reviewId}")
    @RolesAllowed({"admin"})
    public Response deleteReview(@PathParam("placeId") Integer placeId, @PathParam("reviewId") Integer reviewId) {
        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);
        userServices.deleteReview(reviewId, user);
        return Response.seeOther(URI.create("/reviews/" + placeId)).build();
    }
}