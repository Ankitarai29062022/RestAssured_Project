package tests;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.List;
import java.util.stream.Collectors;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;
import com.aventstack.extentreports.ExtentTest;
import Utilities.TestDataHolder;

import base.BaseApiTest;
import Utilities.Utils;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import pojo.Docs;
import pojo.SearchResponse;
import reporting.ExtentTestNGListener;


public class Final_TC_08_03 extends BaseApiTest{

	@DataProvider(name = "olidsProvider")
	public Object[] provideOlids() {
	    // Filter OLIDs with length exactly 8, remove duplicates, and take only first 5
	    List<String> filtered = TestDataHolder.getAllAuthorKeys().stream()
	            .filter(olid -> olid.length() == 8)
	            .distinct()   // ensure uniqueness
	            .limit(5)
	            .collect(Collectors.toList());

	    return filtered.toArray();
	}
	//*******************************************************************
    //TC_03_Search by author Tolkien sorted by newest editions
	
    @Test
  
    public void FetchOLIDID() {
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


        Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch");

        SearchResponse searchResponse = response.as(SearchResponse.class);
        List<Docs> docs = searchResponse.getDocs();

        for (Docs doc : docs) {
            List<String> authorKey = doc.getAuthorKey();
            Assert.assertNotNull(authorKey, "Author key should not be null");
            TestDataHolder.addAllAuthorKeys(authorKey);
            test.info("Captured AuthorKeys: " + authorKey);
        }
    }
    //************************************************************************************
    // TC_04_Validate OpenLibrary cover image URL using first 5 distinct OLIDs with length = 8")
    
    @Test(dependsOnMethods = "FetchOLIDID", dataProvider = "olidsProvider")
        public void validateCoverImagePerOlid(String olid) throws Throwable {
        ExtentTest test = ExtentTestNGListener.getTest();
        Assert.assertNotNull(olid, "OLID should not be null");

        String size = "M";
        String url = String.format("https://covers.openlibrary.org/a/olid/%s-%s.jpg", olid, size);

        Response response = RestAssured
                .given()
                .when()
                .get(url)
                .then()
                .statusCode(200)
                .extract()
                .response();
        if (response.getStatusCode() == 200) {

        byte[] imageBytes = response.getBody().asByteArray();
        Assert.assertTrue(imageBytes.length > 0, "Image response is empty");
        
        // Save to file
        FileOutputStream fos = new FileOutputStream("downloaded_image.jpg");
        fos.write(imageBytes);
        fos.close();

        System.out.println("Image downloaded successfully!");
    } else {
        System.out.println("Failed to download image. Status code: " + response.getStatusCode());
    }



        test.info("Validated Cover Image URL: " + url);
        Assert.assertEquals(response.getContentType(), "image/jpeg", "Content type mismatch for OLID " + olid);
    }

}