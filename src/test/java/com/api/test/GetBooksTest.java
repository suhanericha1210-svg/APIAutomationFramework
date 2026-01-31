package com.api.test;

import com.api.test.Constants.APIContants;
import com.api.test.util.BaseClass;
import com.api.test.util.GenericHelper;
import com.api.test.util.PropertiesReader;

import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import com.relevantcodes.extentreports.LogStatus;


public class GetBooksTest extends BaseClass implements APIContants {


    @BeforeClass
    public void setUp() throws Exception {
        initializeProperty();
    }

    @Test
    public void getAllBooksData(){
        test.log(LogStatus.INFO, "Test is starting......");
        GetBooksManager getBooksManager = new GetBooksManager();
        try {
            Assert.assertTrue(getBooksManager.validateGetRequest());
        } catch (Exception e) {
            Reporter.log("Testcase has failed with exception" + e, false);
            Assert.assertTrue(false);
        }

        test.log(LogStatus.INFO, "Test is ended......");

    }


}
