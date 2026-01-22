package tests;

import org.testng.annotations.Test;

import com.aventstack.extentreports.gherkin.model.Given;


import io.restassured.RestAssured;
import io.restassured.response.Response;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;



public class Int  {
	//BaseURI=https://petstore.swagger.io/v2/store/order
	@Test
	public void PostApi() {
		
		String res =RestAssured.given().baseUri("https://petstore.swagger.io/").header("Content-type","Application/json")
				.body("{  \"id\": 1,  \"petId\": 2,  \"quantity\": 2,  \"shipDate\": \"2026-01-20T06:29:44.322Z\",  \"status\": \"placed\",  \"complete\": true}")
				.when().post("v2/store/order")
				.then().log().all().body("status", equalTo("placed")).statusCode(200).toString();
		System.out.println(res);
		
	
		
	}
	

}
