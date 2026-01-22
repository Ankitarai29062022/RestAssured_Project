package tests;

import io.restassured.RestAssured;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;

import io.restassured.response.Response;
import pojo.SearchResponse;
import reporting.ExtentTestNGListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.aventstack.extentreports.ExtentTest;
import Utilities.ExcelUtils;
import base.BaseApiTest;
import java.util.List;



@Listeners(reporting.ExtentTestNGListener.class)

public class Final_TC05_VerifyTitle_WithData_inExcel extends BaseApiTest{
	private static final Logger logger = LogManager.getLogger(Final_TC05_VerifyTitle_WithData_inExcel.class);


   
	 /**
     *  Use DataProvider to fetch multiple titles from Excel and validate in UI
     */
    
	
 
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
		  
		  @Test(dataProvider = "titleData",groups= {"Regression"})
		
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


		      Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");
		      Assert.assertEquals(response.getContentType(), "application/json", "Content type mismatch");

		      SearchResponse searchResponse = response.as(SearchResponse.class);

		      test.info("Search query: <b>" + title + "</b>");
		      test.info("NumFound: <b>" + searchResponse.getNumFound() + "</b>");
		      logger.debug("Response: " + response.asString());
		       logger.info("Status code: " + response.getStatusCode());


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
		  //=================================================================================

  
    
}