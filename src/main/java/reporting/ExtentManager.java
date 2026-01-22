package reporting;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {
    private static ExtentReports extent;
    
   

    public static ExtentReports getInstance() {
        if (extent == null) {
            // Create a timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

            // Build a unique report file name
            String reportPath = "target/ExtentReport_" + timestamp + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setReportName("API Test Report");
            spark.config().setDocumentTitle("OpenLibrary API Automation");

            extent = new ExtentReports();
            extent.attachReporter(spark);

            // Add system info
            extent.setSystemInfo("Framework", "RestAssured + TestNG");
            try {
				extent.setSystemInfo("Tester", Utilities.Utils.loadConfig("tester"));
			} catch (Exception e) {
			
				e.printStackTrace();
			}
        }
        return extent;
    }
}