package iit.edu.tms.auth;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

public class OrganizerSession {

    private boolean authenticated = false;
    private String adminPassword;

    public OrganizerSession() {
        loadConfig();
    }

    private void loadConfig() {
        try (InputStream inputStream = OrganizerSession.class
                .getClassLoader()
                .getResourceAsStream("config.yaml")) {

            if (inputStream == null) {
                throw new RuntimeException("config.yaml not found in classpath");
            }

            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);

            Map<String, Object> admin = (Map<String, Object>) data.get("admin");
            adminPassword = (String) admin.get("password");

            if (adminPassword == null) {
                throw new RuntimeException("admin.password missing in config.yaml");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load config.yaml", e);
        }
    }

    public boolean login(String password) {
        if (adminPassword.equals(password)) {
            authenticated = true;
        }
        return authenticated;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void logout() {
        authenticated = false;
    }
}