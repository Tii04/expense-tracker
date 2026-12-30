package tiicorp.controller;

import io.javalin.http.Handler;
import tiicorp.model.Person;
import tiicorp.persistence.PersonDAO;
import tiicorp.server.Routes;
import tiicorp.server.ServiceRegistry;
import tiicorp.server.TiiCorpServer;

import java.util.Objects;

public class PersonController {

    public static final Handler logout = ctx -> {
        ctx.sessionAttribute(TiiCorpServer.SESSION_USER_KEY, null);
        ctx.redirect(Routes.LOGIN_PAGE);
    };

    private static final PersonDAO personDAO = ServiceRegistry.lookup(PersonDAO.class);
    public static final Handler login = context -> {
        String email = context.formParamAsClass("email", String.class)
                .check(Objects::nonNull, "Email is required")
                .get();

        Person person = personDAO.savePerson(new Person(email));
        context.sessionAttribute(TiiCorpServer.SESSION_USER_KEY, person);
        context.redirect(Routes.EXPENSES);
    };
}
