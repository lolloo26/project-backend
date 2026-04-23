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

@Path("/login")
@DenyAll
public class LoginPage {
    private final UserServices loginService;
    private final Template loginTemplate;

    public LoginPage(UserServices loginService, @Location("login.qute.html") Template loginTemplate) {
        this.loginService = loginService;
        this.loginTemplate = loginTemplate;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    @PermitAll
    public TemplateInstance login() {
        return loginTemplate.data("msg", "");
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @PermitAll
    public Response doLogin(@FormParam("username") String username, @FormParam("password") String password) {
        String result = loginService.login(username, password);
        if (!result.equals("SUCCESS")) {
            return Response.status(Response.Status.OK)
                    .entity(loginTemplate.data("msg", result))
                    .build();
        }
        return Response.seeOther(URI.create("/")).build();
    }
    @GET
    @Produces(MediaType.TEXT_HTML)
    @PermitAll
    public TemplateInstance login(@QueryParam("error") String error) {
        String msg = "";
        if (error != null) {
            msg = "Credenziali non valide. Riprova.";
        }
        return loginTemplate.data("msg", msg);
    }
}