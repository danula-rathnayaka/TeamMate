package iit.edu.tms.auth;

import iit.edu.tms.exception.ConfigurationException;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class OrganizerSession {
    private boolean authenticated = false; // Tracks authenticated status
    private String adminPassword; // Loaded admin password from config

    public OrganizerSession() throws ConfigurationException {
        // Load admin password from config.yaml
        loadConfig(); // SQ UPD - 2.1.1.1 & VAP 2.1.1.1 & ITF 2.1.1.1
    }

    private void loadConfig() throws ConfigurationException {
        // Load config.yaml from classpath
        try (InputStream inputStream = OrganizerSession.class.getClassLoader().getResourceAsStream("config.yaml")) {

            // If file not found throw error
            if (inputStream == null) {
                throw new ConfigurationException("Configuration file 'config.yaml' not found in classpath. Please ensure the file exists.");
            }

            Yaml yaml = new Yaml();
            // Parse YAML file into a Map
            Map<String, Object> data = yaml.loadAs(inputStream, Map.class);

            // If data doesnt exists or admin key does not exist throw error
            if (data == null || !data.containsKey("admin")) {
                throw new ConfigurationException("Invalid YAML structure: missing 'admin' section in configuration file.");
            }

            // Retrieve admin section
            Map<String, Object> admin = (Map<String, Object>) data.get("admin");
            // If admin does not have data throw error
            if (admin == null) {
                throw new ConfigurationException("Invalid YAML structure: 'admin' section is null in configuration file.");
            }

            // Extract the admin password used for login checks
            adminPassword = (String) admin.get("password");

            // If password properly is not present error
            if (adminPassword == null) {
                throw new ConfigurationException("Required property 'admin.password' is missing in configuration file.");
            }

        // SQ UPD - 2.1.1.2 & VAP 2.1.1.2 & & ITF 2.1.1.2
        } catch (IOException e) {
            // Handles cases where reading the config file fails
            throw new ConfigurationException(String.format("Failed to read configuration file: %s", e.getMessage()), e);
        } catch (ClassCastException e) {
            // Handles incorrect YAML structures or type mismatches
            throw new ConfigurationException("Invalid YAML structure: type mismatch in configuration file.", e);
        }
    }

    public boolean login(String password) {
        // Check password and update authentication state
        if (password == null) {
            return false;
        }
        // Check password valid and update status
        authenticated = adminPassword.equals(password);
        return authenticated;
    }

    public boolean isAuthenticated() {
        // Returns true if logged in
        return authenticated;
    }

    public void logout() {
        // Clears authentication state
        authenticated = false;
    }
}