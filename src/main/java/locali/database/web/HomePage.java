package locali.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import locali.database.persistence.entity.User;
import locali.database.service.UserServices;

@Path("")
@DenyAll
public class HomePage {
    private final Template homeTemplate;
    private final UserServices registrationService;

    public HomePage(@Location("home.qute.html") Template homeTemplate, UserServices registrationService) {
        this.homeTemplate = homeTemplate;
        this.registrationService = registrationService;
    }

    @GET
    @PermitAll
    public TemplateInstance get() {
        String username = registrationService.getLoggedUsername();
        User utente = (username != null) ? registrationService.findByUsername(username) : null;

        return homeTemplate.data("user", utente);
    }
}