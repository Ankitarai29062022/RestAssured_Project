package Utilities;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelUtils {

	public static List<String> getTitlesFromExcel(String filePath, String sheetName) {
	    List<String> titles = new ArrayList<>();
	    try (FileInputStream fis = new FileInputStream(filePath);
	         Workbook workbook = WorkbookFactory.create(fis)) {

	        Sheet sheet = workbook.getSheet(sheetName);

	        // Start from row 1 to skip header
	        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
	            Row row = sheet.getRow(i);
	            if (row != null) {
	                Cell cell = row.getCell(0); // assuming titles are in first column
	                if (cell != null) {
	                    titles.add(cell.getStringCellValue().trim());
	                }
	            }
	        }
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	    return titles;
	}
}