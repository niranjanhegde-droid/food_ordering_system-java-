package com.foodapp.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads database connection settings from db.properties.
 * The properties file is looked up first on disk (so it can be edited
 * without recompiling) and falls back to the bundled resource copy.
 */
public class DBConfig {

    private static final Properties props = new Properties();
    private static boolean loaded = false;

    private static void load() {
        if (loaded) return;
        try (InputStream in = new FileInputStream("db.properties")) {
            props.load(in);
            loaded = true;
            return;
        } catch (IOException ignored) {
            // fall through to classpath resource
        }
        try (InputStream in = DBConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: could not load db.properties, using defaults: " + e.getMessage());
        }
        loaded = true;
    }

    public static String getUrl() {
        load();
        return props.getProperty("db.url", "jdbc:mysql://localhost:3306/food_ordering_system?useSSL=false&serverTimezone=UTC");
    }

    public static String getUser() {
        load();
        return props.getProperty("db.user", "root");
    }

    public static String getPassword() {
        load();
        return props.getProperty("db.password", "");
    }
}
