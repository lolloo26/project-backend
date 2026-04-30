package locali.database.web;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import locali.database.service.UserServices;
import java.net.URI;

@Path("/logout")
public class LogoutPage {
    private final UserServices userServices;

    public LogoutPage(UserServices userServices) {
        this.userServices = userServices;
    }

    @GET
    @PermitAll
    public Response logout() {
        return Response.seeOther(URI.create(""))
                .header("Set-Cookie", "quarkus-credential=; Max-Age=0; Path=/")
                .build();
    }
}