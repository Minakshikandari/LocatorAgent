/* ExcelWriter Class
 * Purpose:
  Converts locator data into an Excel report.
 * Output File:
  locator-ranking.xlsx
  Columns:
  - Tag Name
  - Text
  - ID
  - Name
  - Best XPath
  - Score
  Why needed:
  Helps QA engineers visually analyze and reuse locators.*/
package locatorAgent;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;


import java.io.FileOutputStream;
import java.util.List;

public class ExcelWriter {

    public static void write(List<locatorAgent.LocatorInfo> list) throws Exception {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Locator Ranking");

        Row header = sheet.createRow(0);

        header.createCell(0).setCellValue("Tag");
        header.createCell(1).setCellValue("Text");
        header.createCell(2).setCellValue("ID");
        header.createCell(3).setCellValue("Name");
        header.createCell(4).setCellValue("Best XPath");
        header.createCell(5).setCellValue("Score");

        int rowNum = 1;

        for (locatorAgent.LocatorInfo info : list) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(info.getTagName());
            row.createCell(1).setCellValue(info.getText());
            row.createCell(2).setCellValue(info.getId());
            row.createCell(3).setCellValue(info.getName());
            row.createCell(4).setCellValue(info.getXpath());
            row.createCell(5).setCellValue(info.getScore());
        }

        for (int i = 0; i <= 5; i++) {
            sheet.autoSizeColumn(i);
        }

        FileOutputStream fos = new FileOutputStream("locator-ranking.xlsx");
        workbook.write(fos);
        workbook.close();
        fos.close();
    }
}