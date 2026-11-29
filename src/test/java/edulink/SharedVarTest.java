package edulink;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Disabled;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class SharedVarTest {
    private static final String PATH_SCRIPT_INJECT = "src/test/java/edulink/script-inject.sql";
    private static final String PATH_SCRIPT_DESTROY = "src/test/java/edulink/script-destroy.sql";

    @Inject
    @ConfigProperty(name = "%test.quarkus.datasource.jdbc.url")
    private String JDBC_URL;
    @Inject
    @ConfigProperty(name = "%test.quarkus.datasource.username")
    private String DB_USER;
    @Inject
    @ConfigProperty(name = "%test.quarkus.datasource.password")
    private String DB_PASSWORD;

    public void injectDataScript() throws FileNotFoundException, IOException, SQLException {
        StringBuilder sqlScript = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(PATH_SCRIPT_INJECT))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sqlScript.append(line);
                sqlScript.append("\n");
            }
        }
        try (Connection connection = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD);
            Statement statement = connection.createStatement()) {
            statement.execute(sqlScript.toString());
        }
    }

    public void destroyDataScript() throws FileNotFoundException, IOException, SQLException {
        StringBuilder sqlScript = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(PATH_SCRIPT_DESTROY))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sqlScript.append(line);
                sqlScript.append("\n");
            }
        }
        try (Connection connection = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD);
            Statement statement = connection.createStatement()) {
            statement.execute(sqlScript.toString());
        }
    }
}
