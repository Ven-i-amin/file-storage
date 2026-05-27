package ru.vsu.file.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ApplicationConfig {
    private static final String CONFIG_FILE = "application.properties";

    private final String url;
    private final String user;
    private final String password;

    private ApplicationConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static int loadServerPort() {
        Properties properties = new Properties();

        try (InputStream input = ApplicationConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + CONFIG_FILE, e);
        }

        String port = properties.getProperty("server.port");
        if (port == null || port.isBlank()) {
            return 8080;
        }
        return Integer.parseInt(port);
    }

    public static ApplicationConfig load() {
        Properties properties = new Properties();

        try (InputStream input = ApplicationConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found");
            }

            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + CONFIG_FILE, e);
        }

        return new ApplicationConfig(
                getRequiredValue(properties, "database.url", "DATABASE_URL"),
                getRequiredValue(properties, "database.user", "DATABASE_USER"),
                getRequiredValue(properties, "database.password", "DATABASE_PASSWORD")
        );
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    private static String getRequiredValue(Properties properties, String propertyName, String environmentName) {
        String value = System.getenv(environmentName);

        if (value == null || value.isBlank()) {
            value = properties.getProperty(propertyName);
        }

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Property " + propertyName + " or environment variable " + environmentName + " is required"
            );
        }

        return value;
    }
}
