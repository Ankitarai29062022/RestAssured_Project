package tests;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;

import Utilities.ExcelUtils;
import Utilities.Utils;
import base.BaseApiTest;
import config.Endpoints;
import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import pojo.Docs;
import pojo.EditionDoc;
import pojo.SearchResponse;
import reporting.ExtentTestNGListener;


public class Practice extends BaseApiTest {
	
	
	 //Used DataProvider to fetch multiple titles from Excel and validate in UI
	  @DataProvider(name = "titleData")
	    public Object[][] getTitlesData() {
	        String filePath = "src\\test\\java\\testData\\Testdata.xlsx";
	        String sheetName = "Titles";
	        List<String> titles = ExcelUtils.getTitlesFromExcel(filePath, sheetName);

	        Object[][] data = new Object[titles.size()][1];
	        for (int i = 0; i < titles.size(); i++) {
	            data[i][0] = titles.get(i);
	        }
	        return data;
	    }
	  
	 
//===================TC_02==========================================================
	// "TC_02_Search by title and validate response"
	  
	  @Test(dataProvider = "titleData")
	 
	  public void TC_02_testSearch_Filter_title(String title) {
	      ExtentTest test = ExtentTestNGListener.getTest();
	      
	      Response response = RestAssured
	                .given()
	                .spec(requestSpec)   // fresh base spec
	                .queryParams("title",title) // only this test’s params
	                .log().uri()
	                .when()
	                .get("/search.json")
	                .then()
	                .statusCode(200)
	                .extract()
	                .response();


	      test.info("Final Endpoint : "+Endpoints.BASE_URI + Endpoints.SEARCH + "?title=" + title);

	      Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");
	      Assert.assertEquals(response.getContentType(), "application/json", "Content type mismatch");

	      SearchResponse searchResponse = response.as(SearchResponse.class);

	      test.info("Search query: <b>" + title + "</b>");
	      test.info("NumFound: <b>" + searchResponse.getNumFound() + "</b>");

	      Assert.assertTrue(searchResponse.getNumFound() > 0, "Expected at least one result");
	      Assert.assertNotNull(searchResponse.getDocs(), "Docs list should not be null");
	      Assert.assertFalse(searchResponse.getDocs().isEmpty(), "Docs list should not be empty");

	      // Log first few titles
	      for (int i = 0; i < Math.min(5, searchResponse.getDocs().size()); i++) {
	          String fetchedTitle = searchResponse.getDocs().get(i).getTitle();
	          System.out.println("Title " + (i+1) + ": " + fetchedTitle);
	          test.info("Title " + (i+1) + ": <b>" + fetchedTitle + "</b>");
	          Assert.assertTrue(fetchedTitle.toLowerCase().contains(title.toLowerCase().split(" ")[0]),
	                  "Title should contain at least part of the search keyword");
	      }
	  }
	  
	  //=======================TC01_Search by q and validate response time and content===========

    @Test()
   public void TC_01_testSearch_Filter_q() {
        ExtentTest test = ExtentTestNGListener.getTest();
        Response response = RestAssured
                .given()
                .spec(requestSpec)   // fresh base spec
                .queryParams("q",Utils.loadConfig("TC01_q")) // only this test’s params
                .log().uri()
                .when()
                .get("/search.json")
                .then()
                .body("numFound",greaterThan(0))  //have used Hamcrest matcher for validation
                .statusCode(200)
                .extract()
                .response();
        
        //===========================Pojo Class Uses============================
        
        SearchResponse sr=response.as(SearchResponse.class);
        System.out.println(sr.getDocs().size());
        for(int i=0;i<sr.getDocs().size();i++){
        	System.out.println(sr.getDocs().get(i).getAuthorName().get(1));
        	if(sr.getDocs().get(i).getAuthorName().contains("Jude Fisher")) {
        		System.out.println(sr.getDocs().get(i).getAuthorKey());
        	}
        	
        }
        //=========================Json Path Uses===============================
//      JsonPath js=new JsonPath(response.asString());
//      System.out.println(js.getString("documentation_url"));
//      System.out.println(js.getString("docs[1].ia[5]"));
//      
//   // Get all docs as a list of maps
//      List<Map<String, Object>> docs = js.getList("docs");
//System.out.println("docs.size value" +docs.size());
//      // Iterate and print all fields
////Print authorKey having author name Mark Cohen
//
//
//      for (int i = 0; i < docs.size(); i++) {
//          Map<String, Object> doc = docs.get(i);
//          System.out.println("Doc #" + (i+1));
//          for (Map.Entry<String, Object> entry : doc.entrySet()) {
//             // System.out.println(entry.getKey() + " : " + entry.getValue());
//              
//              if(entry.getValue().equals("Mark Cohen")) {
//            	 //get author key values for this
//              }
//             
//          }
//          System.out.println("------------------------------------------------");
//      }

      
    
      
  
     
      
//      SearchResponse searchResponse=response.as(SearchResponse.class);
//
//
//        // Log query and results
//        test.info("Final Endpoint : "+Endpoints.BASE_URI + Endpoints.SEARCH + "?q=" + ""+Utils.loadConfig("TC01_title"));
//        test.info("Search query: <b>"+Utils.loadConfig("TC01_title")+"</b>");
//        test.info("NumFound: <b>" + searchResponse.getNumFound() + "</b>");
//        test.info("First Title : <b>" + searchResponse.getQ() + "</b>");
//        
//      
//
//        // Validate response time
//        long responseTime = response.getTime(); // in ms
//        test.info("Response Time: <b>" + responseTime + " ms</b>");
//
//        // Assert response time threshold (example: 5000 ms)
//        Assert.assertTrue(responseTime < 8000, "Response time exceeded threshold: " + responseTime + " ms");
//
//        // Validate content
//        Assert.assertTrue(searchResponse.getNumFound() > 0, "Expected at least one result");
//        Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");
//        Assert.assertEquals(response.getContentType(), "application/json", "Content type mismatch");
//        Assert.assertTrue(searchResponse.getDocs() != null && !searchResponse.getDocs().isEmpty(), "Docs list should not be empty");
//        Assert.assertEquals(searchResponse.getQ(), "the lord of the rings", "Query mismatch");
//        Assert.assertTrue(searchResponse.getDocs().get(0).getTitle().toLowerCase().contains("lord of the rings"), "Title should contain search keyword");

        
    }
    
 


}