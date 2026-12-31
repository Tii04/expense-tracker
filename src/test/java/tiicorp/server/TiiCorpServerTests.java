package tiicorp.server;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TiiCorpServerTests {
    @Test
    public void ifServerStartsThenItIsProperlyConfigured() {
        TiiCorpServer server = new TiiCorpServer();
        server.start(0);
        assertThat(server.port()).isGreaterThan(0);
    }
}
