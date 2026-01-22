package base;

import org.apache.commons.collections4.bag.SynchronizedSortedBag;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import reporting.ExtentTestNGListener;

@Listeners({ExtentTestNGListener.class})
public class BaseApiTest {

    protected static RequestSpecification requestSpec;
    

    @BeforeSuite(alwaysRun = true)
  

    public void globalSetup() {
        RestAssured.baseURI = "https://openlibrary.org";

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(RestAssured.baseURI)
                .addHeader("Content-Type", "application/json")
                .build();
    }
    
    @BeforeSuite(alwaysRun = true)
    
    public void tearDown() {
    	System.out.println();
    }
    
    
}