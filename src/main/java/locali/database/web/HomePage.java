package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

@Path("/")
@PermitAll
public class HomePage {
    private final Template homeTemplate;
    private final UserServices userServices;

    public HomePage(@Location("home.qute.html") Template homeTemplate, UserServices userServices) {
        this.homeTemplate = homeTemplate;
        this.userServices = userServices;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        String username = userServices.getLoggedUsername();
        User user = (username != null) ? userServices.findByUsername(username) : null;

        return homeTemplate
                .data("user", user)
                .data("username", username);
    }
}