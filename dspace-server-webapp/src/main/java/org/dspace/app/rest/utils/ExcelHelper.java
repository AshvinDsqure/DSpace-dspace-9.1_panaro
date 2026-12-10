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
import org.dspace.app.rest.model.EPersonRest;
import org.dspace.app.rest.model.EventRest;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class ExcelHelper {

    public static void main(String[] args) {
       // System.out.println("Formatted Date and Time: " + DateFormateddmmyyyy("2023-02-24T05:20:35Z"));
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

    static String[] AUDIT_REPORT_HEADERs = {
            "Sr. No.",
            "Title",
            "Dspace Object",
            "User Name",
            "School Name",
            "Province",
            "Action",
            "Action Date",
    };
    static String AUDIT_REPORT_SHEET = "Audit Report";

    public static ByteArrayInputStream tutorialsToExcelAuditReport(List<EventRest> eventRests) {

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            Sheet sheet = workbook.createSheet(AUDIT_REPORT_SHEET);
            Row headerRow = sheet.createRow(0);
            // Create the font and set it to bold
            Font font = workbook.createFont();
            font.setBold(true); // Set the font to bold
            // Create a cell style and apply the font
            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(font);
            for (int col = 0; col < AUDIT_REPORT_HEADERs.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(AUDIT_REPORT_HEADERs[col]);
                cell.setCellStyle(headerCellStyle);
            }

            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");

            int rowIdx = 1;
            int i = 1;
            for (EventRest event : eventRests) {
                Row row = sheet.createRow(rowIdx++);
                // 1. Sr. No.
                row.createCell(0).setCellValue(i);
                // 2. Title
                row.createCell(1).setCellValue(event.getTitle() != null ? event.getTitle() : "");
                // 3. Dspace Object
                row.createCell(2).setCellValue(event.getDspaceObject() != null ? event.getDspaceObject() : "");
                // 4. User Name
                String userName = "";
                EPersonRest ePersonRest = event.getePersonRest();
                if (ePersonRest != null) {
                    if (ePersonRest.getName() != null && !ePersonRest.getName().trim().isEmpty()) {
                        userName = ePersonRest.getName();
                    } else if (ePersonRest.getEmail() != null) {
                        userName = ePersonRest.getEmail();
                    }
                }
                row.createCell(3).setCellValue(userName);
                // 5. School Name
                row.createCell(4).setCellValue(event.getSchoolname() != null ? event.getSchoolname() : "");
                // 6. Province
                row.createCell(5).setCellValue(event.getProvince() != null ? event.getProvince() : "");
                // 7. Action
                row.createCell(6).setCellValue(event.getAction() != null ? event.getAction() : "");
                // 8. Action Date
                String actionDateStr = "";
                if (event.getActionDate() != null) {
                    try {
                        actionDateStr = formatter.format(event.getActionDate());
                    } catch (Exception e) {
                        actionDateStr = event.getActionDate().toString();
                    }
                }
                row.createCell(7).setCellValue(actionDateStr);
                i++;
            }
            workbook.write(out);
            out.close();
            workbook.close();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("fail to import data to Excel file: " + e.getMessage());
        }
    }
}