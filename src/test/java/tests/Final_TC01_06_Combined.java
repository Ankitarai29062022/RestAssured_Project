package tests;


import static org.hamcrest.Matchers.*;


import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;

import Utilities.ExcelUtils;
import Utilities.Utils;
import base.BaseApiTest;
import config.Endpoints;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import pojo.Docs;
import pojo.EditionDoc;
import pojo.SearchResponse;
import reporting.ExtentTestNGListener;


public class Final_TC01_06_Combined extends BaseApiTest {
	 /**
     * Test individual API with different validation
     */
	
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


        SearchResponse searchResponse = response.as(SearchResponse.class);

       
      // Validate response time
        long responseTime = response.getTime(); // in ms
        test.info("Response Time: <b>" + responseTime + " ms</b>");
        test.info("Endpoint : "+Endpoints.BASE_URI + Endpoints.SEARCH + "?q=" + ""+Utils.loadConfig("TC01_title"));
        test.info("Search query: <b>"+Utils.loadConfig("TC01_title")+"</b>");
       
        // Assert response time threshold (example: 5000 ms)
        Assert.assertTrue(responseTime < 8000, "Response time exceeded threshold: " + responseTime + " ms");

        // Validate content
        Assert.assertTrue(searchResponse.getNumFound() > 0, "Expected at least one result");
        Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");
        Assert.assertEquals(response.getContentType(), "application/json", "Content type mismatch");
        Assert.assertTrue(searchResponse.getDocs() != null && !searchResponse.getDocs().isEmpty(), "Docs list should not be empty");
        Assert.assertEquals(searchResponse.getQ(), "the lord of the rings", "Query mismatch");
        Assert.assertTrue(searchResponse.getDocs().get(0).getTitle().toLowerCase().contains("lord of the rings"), "Title should contain search keyword");
        // Log query and results
        test.info("NumFound: <b>" + searchResponse.getNumFound() + "</b>");
        test.info("First Title : <b>" + searchResponse.getQ() + "</b>");
        
        
    }
    
  //===================TC_02==========================================================
  	// TC_02_Search by title and validate response"
	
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
	  
	
    
   //================TC_03_Search by author and sorted by newest editions============
   
    @Test(groups= {"Sanity"})
   
     public void TC_03_testSearch_filter_Author_Sort() {
        ExtentTest test = ExtentTestNGListener.getTest();
        
        Response response = RestAssured
                .given()
                .spec(requestSpec)   // fresh base spec
                .queryParams("author",Utils.loadConfig("author"),"sort",Utils.loadConfig("sort")) // only this test’s params
                .log().uri()
                .when()
                .get("/search.json")
                .then()
                .statusCode(200)
                .extract()
                .response();

        test.info("Final Endpoint: " + Endpoints.BASE_URI + Endpoints.SEARCH +
                  "?author=" + Utils.loadConfig("author") + "&sort=" + Utils.loadConfig("sort"));

        Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");
        SearchResponse searchResponse = response.as(SearchResponse.class);

        List<Docs> docs = searchResponse.getDocs();
        Assert.assertFalse(docs.isEmpty(), "Docs list should not be empty");
        test.info("Number of docs for author " + Utils.loadConfig("author") + ": " + docs.size());

        String authorQuery = Utils.loadConfig("author").toLowerCase();

        // Print books with author containing 'tolkien' and publish year > 2000
        for (Docs doc : docs) {
            List<String> authors = doc.getAuthorName();
            Assert.assertNotNull(authors, "Author list should not be null");

            boolean hasTolkien = authors.stream().anyMatch(a -> a.toLowerCase().contains(authorQuery));
            Assert.assertTrue(hasTolkien, "Author name should contain '" + authorQuery + "'");
           

            Integer year = doc.getFirstPublishYear();
            if (year != null) {
               
                if (year > 1900) {
                    test.info("Book Title with publish year >1900: <b>" + doc.getTitle()+ "</b>");
                    test.info("Authors: <b>" + authors+ "</b>");
                    test.info("First doc publish year: <b>"+ doc.getFirstPublishYear()+ "</b>");
                }
              
            }
        }

        // Verify sorting by newest editions
        Assert.assertNotNull(docs.get(0).getFirstPublishYear(), "first_publish_year should not be null");
        test.info("First doc publish year: " + docs.get(0).getFirstPublishYear());

        for (int i = 1; i < docs.size(); i++) {
            Integer prevYear = docs.get(i-1).getFirstPublishYear();
            Integer currYear = docs.get(i).getFirstPublishYear();
            if (prevYear != null && currYear != null) {
                Assert.assertTrue(prevYear >= currYear, "Results are not sorted by newest editions");
            }
        }

        test.info("NumFound: <b>" + searchResponse.getNumFound() + "</b>");
        Assert.assertTrue(searchResponse.getNumFound() > 0, "Expected at least one result");
    }
    
    //=========================================================================================
    //TC_04_Search by query and pagination and print language of specific lending_identifier_s"
    
    @Test
  
   public void TC_04_testSearch_Filter_q_Page() {
        ExtentTest test = ExtentTestNGListener.getTest();
        
        Response response = RestAssured
                .given()
                .spec(requestSpec)   // fresh base spec
                .queryParams("q",Utils.loadConfig("TC04_q"),"page",Utils.loadConfig("TC04_page")) // only this test’s params
                .log().uri()
                .when()
                .get("/search.json")
                .then()
                .statusCode(200)
                .extract()
                .response();
        
        test.info("Final Endpoint: "+Endpoints.BASE_URI +Endpoints.SEARCH +"?q=" + Utils.loadConfig("TC04_q") 
        	    + "&page=" + Utils.loadConfig("TC04_page"));


        // Metadata validation
        Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");
        Assert.assertEquals(response.getContentType(), "application/json", "Content type mismatch");
        long responseTime = response.getTime();
        Assert.assertTrue(responseTime < 5000, "Response time exceeded threshold: " + responseTime + " ms");
        test.info("Response Time: " + responseTime + " ms");

        // Content validation
        SearchResponse searchResponse = response.as(SearchResponse.class);
        test.info("NumFound: <b>" + searchResponse.getNumFound() + "</b>");
        Assert.assertTrue(searchResponse.getNumFound() > 0, "Expected at least one result");
        Assert.assertNotNull(searchResponse.getDocs(), "Docs list should not be null");
        
        //If entered page number exceeds total pages, docs list will be empty
        Assert.assertFalse(searchResponse.getDocs().isEmpty(), "Docs list should not be empty");

        boolean keywordFound = false;
        for (Docs doc : searchResponse.getDocs()) {
            Assert.assertNotNull(doc.getTitle(), "Title should not be null");
            if (doc.getTitle().toLowerCase().contains(Utils.loadConfig("TC04_q"))) {
                keywordFound = true;
                //print if lending_identifier_s matches
                String lendingId = doc.getLendingIdentifierS();
                if (lendingId != null && lendingId.equalsIgnoreCase("lordofrings00tolk_5")) {
                    List<String> lan = doc.getLanguage();
                    test.info(lan.toString());

                }

                    
            }
        }
        Assert.assertTrue(keywordFound, "At least one title should contain 'lord of the rings'");

        }

    
    //=======================TC05_Description("Search 'crime and punishment' with limited fields")================================


    @Test
  
  	public void TC_05_testSearch_q_Fields() {
  	    ExtentTest test = ExtentTestNGListener.getTest();
  	    
  	  Response response = RestAssured
              .given()
              .spec(requestSpec)   // fresh base spec
              .queryParams("q",Utils.loadConfig("TC_05_q"),"fields",Utils.loadConfig("TC_05_fields")) // only this test’s params
              .log().uri()
              .when()
              .get("/search.json")
              .then()
              .statusCode(200)
              .extract()
              .response();
  	  
 	    test.info("Final Endpoint: " + Endpoints.BASE_URI + Endpoints.SEARCH
  	            + "?q="+Utils.loadConfig("TC_05_q")+"&fields="+Utils.loadConfig("TC_05_fields")+"");

  	    // Metadata validation
  	    Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");
  	    Assert.assertEquals(response.getContentType(), "application/json", "Content type mismatch");
  	    long responseTime = response.getTime();
  	    Assert.assertTrue(responseTime < 5000, "Response time exceeded threshold: " + responseTime + " ms");
  	    test.info("Response Time: " + responseTime + " ms");

  	    // Deserialize response
  	    SearchResponse searchResponse = response.as(SearchResponse.class);
  	    Assert.assertTrue(searchResponse.getNumFound() > 0, "Expected at least one result");
  	    Assert.assertNotNull(searchResponse.getDocs(), "Docs list should not be null");
  	    Assert.assertFalse(searchResponse.getDocs().isEmpty(), "Docs list should not be empty");

  	    // Field-level validation
  	    for (Docs doc : searchResponse.getDocs()) {
  	        Assert.assertNotNull(doc.getKey(), "Key should not be null");
  	        Assert.assertNotNull(doc.getTitle(), "Title should not be null");

  	        // Author validation
  	        if (doc.getAuthorName() != null) {
  	            Assert.assertFalse(doc.getAuthorName().isEmpty(), "Author name list should not be empty");
  	            test.info("Authors: " + doc.getAuthorName());
  	        } else {
  	            test.warning("Missing author_name for doc: " + doc.getKey());
  	        }

  	        // Editions validation
  	        Assert.assertNotNull(doc.getEditions(), "Editions field should be present");
  	        if (doc.getEditions() != null && doc.getEditions().getDocs() != null) {
  	            test.info("Editions count: " + doc.getEditions().getDocs().size());
  	            for (EditionDoc edition : doc.getEditions().getDocs()) {
  	                Assert.assertNotNull(edition.getKey(), "Edition key should not be null");
  	                Assert.assertNotNull(edition.getTitle(), "Edition title should not be null");
  	            }
  	            
  	            }
  	        //find numFound of editions and key of edition doc and key of edition docs when docs key=/works/OL24574391W
  	        
  	        
  	    }
  	}
   
    //===========================================================================================
   // Tc_06_Search by query with specific fields"
    
    @Test
  
    public void TC06_Search_q_Fields() throws Exception {
        ExtentTest test = ExtentTestNGListener.getTest();
        
        Response response = RestAssured
                .given()
                .spec(requestSpec)   // fresh base spec
                .queryParams("q",Utils.loadConfig("TC06_q"),"fields","key,title,author_name,editions,editions.key,editions.title,editions.ebook_access,editions.language") // only this test’s params
                .log().uri()
                .when()
                .get("/search.json")
                .then()
                .statusCode(200)
                .extract()
                .response();
    

        String query = URLEncoder.encode(Utils.loadConfig("TC06_q"), StandardCharsets.UTF_8);
        String fields = "key,title,author_name,editions,editions.key,editions.title,editions.ebook_access,editions.language";

      

        String finalEndpoint = Endpoints.BASE_URI + Endpoints.SEARCH + "?q=" + query + "&fields=" + fields;
        test.info("Final Endpoint: " + finalEndpoint);

        Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");

        SearchResponse searchResponse = response.as(SearchResponse.class);
        Assert.assertFalse(searchResponse.getDocs().isEmpty(), "Docs list should not be empty");

        Docs firstDoc = searchResponse.getDocs().get(0);
        Assert.assertNotNull(firstDoc.getEditions(), "Editions should not be null");


        test.info("First doc title: " + firstDoc.getTitle());
        test.info("Authors: " + firstDoc.getAuthorName());
    }


}