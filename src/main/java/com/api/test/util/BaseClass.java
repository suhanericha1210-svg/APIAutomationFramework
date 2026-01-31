package com.api.test.util;

import org.testng.annotations.Listeners;

@Listeners(ExtentReportListener.class)
public class BaseClass extends ExtentReportListener {

    public static String dir = System.getProperty("user.dir");
    protected static PropertiesReader prop;
    public static String host;

    public static void initializeProperty() {

        // Use Singleton instance instead of new
        prop = PropertiesReader.getInstance();

        // Load only once
        prop.setPropertyFile(dir + "/config/environment.properties");

        // Read from already-loaded properties
        host = prop.getPropertyValue("host");
    }
}
