package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import locali.database.service.UserServices;

import java.net.URI;

@Path("/registration")
@DenyAll
public class RegistrationPage {
    private final UserServices registrationService;
    private final Template registrationTemplate;

    public RegistrationPage(UserServices registrationService, @Location("registration.qute.html") Template registrationTemplate) {
        this.registrationService = registrationService;
        this.registrationTemplate = registrationTemplate;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    @PermitAll
    public TemplateInstance login() {
        return registrationTemplate.data("msg", "");
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @PermitAll
    public Response doRegistration(
            @FormParam("username") String username,
            @FormParam("password") String password,
            @FormParam("confirmPassword") String confirmPassword) {

        String result = registrationService.register(username, password, confirmPassword);

        if (!result.equals("SUCCESS")) {
            return Response.status(Response.Status.OK)
                    .entity(registrationTemplate.data("msg", result))
                    .build();
        }

        return Response.seeOther(URI.create("")).build();
    }
}