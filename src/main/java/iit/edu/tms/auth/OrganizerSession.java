package iit.edu.tms.auth;

import iit.edu.tms.exception.ConfigurationException;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class OrganizerSession {
    private boolean authenticated = false;
    private String adminPassword;

    public OrganizerSession() throws ConfigurationException {
        loadConfig();
    }

    private void loadConfig() throws ConfigurationException {
        try (InputStream inputStream = OrganizerSession.class.getClassLoader().getResourceAsStream("config.yaml")) {

            if (inputStream == null) {
                throw new ConfigurationException("Configuration file 'config.yaml' not found in classpath. Please ensure the file exists.");
            }

            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.loadAs(inputStream, Map.class);

            if (data == null || !data.containsKey("admin")) {
                throw new ConfigurationException("Invalid YAML structure: missing 'admin' section in configuration file.");
            }

            Map<String, Object> admin = (Map<String, Object>) data.get("admin");
            if (admin == null) {
                throw new ConfigurationException("Invalid YAML structure: 'admin' section is null in configuration file.");
            }

            adminPassword = (String) admin.get("password");

            if (adminPassword == null) {
                throw new ConfigurationException("Required property 'admin.password' is missing in configuration file.");
            }

        } catch (IOException e) {
            throw new ConfigurationException(String.format("Failed to read configuration file: %s", e.getMessage()), e);
        } catch (ClassCastException e) {
            throw new ConfigurationException("Invalid YAML structure: type mismatch in configuration file.", e);
        }
    }

    public boolean login(String password) {
        if (password == null) {
            return false;
        }
        authenticated = adminPassword.equals(password);
        return authenticated;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void logout() {
        authenticated = false;
    }
}