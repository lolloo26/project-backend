package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import locali.database.persistence.entity.Review;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

import java.net.URI;
import java.util.List;

@Path("/moderate")
@RolesAllowed({"admin"})
public class ModeratePage {

    private final Template moderateTemplate;
    private final UserServices userServices;

    public ModeratePage(@Location("moderate.qute.html") Template moderateTemplate,
                        UserServices userServices) {
        this.moderateTemplate = moderateTemplate;
        this.userServices = userServices;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@QueryParam("msg") String msg) {
        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);

        List<Review> pending = userServices.getPendingReviews();
        List<User> allUsers = userServices.getAllUsers();

        return moderateTemplate
                .data("user", user)
                .data("username", username)
                .data("pending", pending)
                .data("allUsers", allUsers)
                .data("placeNames", userServices.getPlaceNamesMap())
                .data("userNames", userServices.getMapUserNames())
                .data("msg", msg != null ? msg : "");
    }

    @POST
    @Path("/review/approve/{reviewId}")
    public Response approveReview(@PathParam("reviewId") Integer reviewId) {
        userServices.approveReview(reviewId);
        return Response.seeOther(URI.create("/moderate?msg=Recensione+approvata")).build();
    }

    @POST
    @Path("/review/delete/{reviewId}")
    public Response deleteReview(@PathParam("reviewId") Integer reviewId) {
        String username = userServices.getLoggedUsername();
        User user = userServices.findByUsername(username);
        userServices.deleteReview(reviewId, user);
        return Response.seeOther(URI.create("/moderate?msg=Recensione+eliminata")).build();
    }

    @POST
    @Path("/user/update/{userId}")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response updateUser(
            @PathParam("userId") Integer userId,
            @FormParam("username") String newUsername,
            @FormParam("role") String newRole) {

        String result = userServices.updateUser(userId, newUsername, newRole);
        if (!result.equals("SUCCESS")) {
            return Response.seeOther(URI.create("/moderate?msg=" + result.replace(" ", "+"))).build();
        }
        return Response.seeOther(URI.create("/moderate?msg=Utente+aggiornato")).build();
    }
}