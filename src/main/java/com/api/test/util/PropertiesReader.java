package com.api.test.util;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesReader {

    private static PropertiesReader instance;   // Single instance
    private Properties properties;
    private String propertyFileName;

    // 1. Private constructor
    private PropertiesReader() {
        // empty
    }

    // 2. Public method to get singleton instance (thread-safe)
    public static PropertiesReader getInstance() {
        if (instance == null) {
            synchronized (PropertiesReader.class) {
                if (instance == null) {
                    instance = new PropertiesReader();
                }
            }
        }
        return instance;
    }

    // 3. Set property file ONLY ONCE and load it
    public void setPropertyFile(String propertyFileName) {
        this.propertyFileName = propertyFileName;
        loadProperties();
        System.out.println("Loaded properties file: " + propertyFileName);
    }

    // 4. Load file once
    private void loadProperties() {
        properties = new Properties();
        try (InputStream input = new FileInputStream(this.propertyFileName)) {
            properties.load(input);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load properties file: " + propertyFileName, e);
        }
    }

    // 5. Just read from already-loaded properties
    public String getPropertyValue(String property) {
        if (properties == null) {
            throw new IllegalStateException("Property file not set. Call setPropertyFile() first.");
        }
        return properties.getProperty(property);
    }
}
