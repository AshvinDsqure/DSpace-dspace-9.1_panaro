/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.dspace.app.rest.model.ExcelDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelHelper {

    public static void main(String[] args) {
        System.out.println("Formatted Date and Time: " + DateFormateddmmyyyy("2023-02-24T05:20:35Z"));
    }

    public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static String[] HEADERs = {
            "Sr No",
            "Title",
            "Item Type",
            "Submitted Under",
            "Submission Date",
            "Submitted By",
    };
    static String SHEET = "items";
    public static ByteArrayInputStream tutorialsToExcel(List<ExcelDTO> tutorials) {

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            Sheet sheet = workbook.createSheet(SHEET);
            Row headerRow = sheet.createRow(0);
            // Create the font and set it to bold
            Font font = workbook.createFont();
            font.setBold(true); // Set the font to bold
            // Create a cell style and apply the font
            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(font);
            for (int col = 0; col < HEADERs.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(HEADERs[col]);
                cell.setCellStyle(headerCellStyle);
            }


            int rowIdx = 1;
            int i = 1;
            for (ExcelDTO item : tutorials) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(i);
                row.createCell(1).setCellValue(item.getTitle());
                row.createCell(2).setCellValue(item.getType());
                row.createCell(3).setCellValue(item.getHierarchy());
                //System.out.println("item.getUploaddate():::::::::::::::::"+item.getUploaddate());
                row.createCell(4).setCellValue(DateFormateddmmyyyy(item.getUploaddate()));
                row.createCell(5).setCellValue(item.getUploadedby());
                i++;
            }
            /*FileOutputStream out1 = new FileOutputStream( new File("D:\\item.xlsx"));
            workbook.write(out1);
            out1.flush();
            out1.close();*/
            workbook.write(out);
            out.close();
            workbook.close();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("fail to import data to Excel file: " + e.getMessage());
        }
    }
    public static String DateFormateddmmyyyy(String dates) {
        try {
            Instant instant = Instant.parse(dates);
            ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(instant, java.time.ZoneId.of("UTC"));
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss");
            String formattedDateTime = zonedDateTime.format(formatter);
            return formattedDateTime;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}