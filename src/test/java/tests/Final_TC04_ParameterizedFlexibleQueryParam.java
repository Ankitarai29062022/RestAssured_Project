package tests;

import io.restassured.RestAssured;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;

import io.restassured.response.Response;
import pojo.SearchResponse;
import reporting.ExtentTestNGListener;

import io.restassured.path.json.JsonPath;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;

import Utilities.ExcelUtils;
import base.BaseApiTest;

import Utilities.Utils;
import config.Endpoints;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


@Listeners(reporting.ExtentTestNGListener.class)

public class Final_TC04_ParameterizedFlexibleQueryParam extends BaseApiTest {

	private static final Logger logger = LogManager.getLogger(Final_TC04_ParameterizedFlexibleQueryParam.class);
	 /**
     * This data provider accepts different query Parameters keys and values.
     */
	@DataProvider(name = "queries")
    public Object[][] queries() {
        return new Object[][] {
            { Map.of("q", "the lord of the rings") },
            { Map.of("title", "the lord of the rings") },
            { Map.of("author", "tolkein", "sort", "new") },
            { Map.of("q", "the lord of the rings", "page", "2") },
            { Map.of("q", "crime and punishment", "fields", "key,title,author_name,editions") }
            
        };
    }
    
    //*************************************************************************************

    @Test(dataProvider = "queries")

    public void TC01_testSearchEndpoint_MultipleQueryParam(Map<String, String> queryParams) {
        ExtentTest test = ExtentTestNGListener.getTest();

        Response response = RestAssured
                .given()
                .spec(requestSpec)   // fresh base spec
                .queryParams(queryParams) // only this test’s params
                .log().uri()
                .when()
                .get("/search.json")
                .then()
                .statusCode(200)
                .extract()
                .response();



        test.info("Query parameters: <b>" + queryParams.toString() + "</b>");
        test.info(response.header("Content-Type"));
        test.info(response.getTimeIn(TimeUnit.MILLISECONDS) + " ms response time");
        test.info(response.statusCode() + " status code");
        logger.info("Response received for query params: " + queryParams.toString());

        JsonPath json = response.jsonPath();
        String prettyBody = json.prettify();
        test.info("<pre>" + prettyBody + "</pre>");
        if(response.statusCode() != 200) {
			test.fail("API returned error: " + prettyBody);
			Assert.fail("Unexpected response status: " + response.getStatusCode());
		}
       
        // Root validations
        Assert.assertTrue(json.getInt("numFound") >= 0, "numFound should be non-negative");
        Assert.assertEquals(json.getInt("numFound"), json.getInt("num_found"), "numFound and num_found must match");
        Assert.assertNotNull(json.getInt("start"), "start must not be null");
        Assert.assertNotNull(json.getBoolean("numFoundExact"),"numFoundExact must be boolean,Either true or False");
        Assert.assertEquals(json.get("documentation_url"),Utils.loadConfig("documentation_url") ,"Documentaion url is incorrect");
        // Docs validations
       
        List<Map<String, Object>> docs = json.getList("docs");
      

        if (!docs.isEmpty()) {
            Map<String, Object> firstDoc = docs.get(0);
            validateDoc(firstDoc);
        }
    }

    //*********************************************************************************
    
    

    private void validateDoc(Map<String, Object> doc) {
        Assert.assertNotNull(doc.get("title"), "Title must not be null");
        Assert.assertNotNull(doc.get("key"), "Key must not be null");
        Assert.assertTrue(((List<String>) doc.get("author_name")).size() > 0, "Author name list must not be empty");

        String ebookAccess = (String) doc.get("ebook_access");
        if (ebookAccess != null) {
            Assert.assertTrue(
                Arrays.asList("public", "borrowable", "restricted", "no_ebook").contains(ebookAccess),
                "ebook_access must be one of allowed values"
            );
        }
    }
}