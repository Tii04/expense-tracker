package tiicorp.server;

import org.junit.jupiter.api.Test;
import tiicorp.persistence.PersonDAO;
import tiicorp.persistence.collectionbased.PersonDAOImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ServiceRegistryTests {

    @Test
    public void configureService() {
        PersonDAO dao = new PersonDAOImpl();
        ServiceRegistry.configure(PersonDAO.class, dao);
        assertThat(ServiceRegistry.lookup(PersonDAO.class)).isEqualTo(dao);
    }

    @Test
    public void registryNotInitialised() {
        assertThatThrownBy(() -> ServiceRegistry.lookup(TiiCorpServer.class))
                .isInstanceOf(RuntimeException.class)
                .hasMessageStartingWith("No service configured for");
    }
}