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
import org.dspace.app.rest.model.TrendingGeolocationsDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TrendingGeolocationExcelHelper {

    public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static String[] BreakUpbyGeolocations_HEADERs = {
            "Country",
            "City",
            "View",
            "Download",
            "Search"
    };
    static String[] BreakUpbyType_HEADERs = {
            "Type",
            "View",
            "Download"
    };

    static String[] TrendingItem_HEADERs = {
            "Sr No",
            "Title",
            "View",
            "Download"
    };

    static String BreakUpbyGeolocations_sheet = "BreakUp by Geolocations";
    static String BreakUpbyType_sheet = "BreakUp by Type";
    static String TrendingItem_sheet = "Top 10 Trending Item";

    //Trending Item
    public static ByteArrayInputStream tutorialsToExcel(HashMap<String, List<TrendingGeolocationsDTO>> map) {
        List<TrendingGeolocationsDTO> breakUpbyGeolocations_list = new ArrayList<>();
        List<TrendingGeolocationsDTO> breakUpbyType_list = new ArrayList<>();
        List<TrendingGeolocationsDTO> trendingItem_list = new ArrayList<>();
        if (map.get("A") != null) {
            breakUpbyGeolocations_list = map.get("A");
        }
        if (map.get("B") != null) {
            breakUpbyType_list = map.get("B");
        }
        if (map.get("C") != null) {
            trendingItem_list = map.get("C");
        }
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            //BreakUp by Geolocations
            if (breakUpbyGeolocations_list != null) {
                // Create the font and set it to bold
                Font font = workbook.createFont();
                font.setBold(true); // Set the font to bold
                // Create a cell style and apply the font
                CellStyle headerCellStyle = workbook.createCellStyle();
                headerCellStyle.setFont(font);
                Sheet sheet = workbook.createSheet(BreakUpbyGeolocations_sheet);
                Row headerRow = sheet.createRow(0);
                for (int col = 0; col < BreakUpbyGeolocations_HEADERs.length; col++) {
                    Cell cell = headerRow.createCell(col);
                    cell.setCellValue(BreakUpbyGeolocations_HEADERs[col]);
                    cell.setCellStyle(headerCellStyle);
                }
                int rowIdx = 1;
                int i = 1;
                int viewsum=0;
                int downloadsum=0;
                int searchsum=0;
                for (TrendingGeolocationsDTO item : breakUpbyGeolocations_list) {
                    viewsum=viewsum+item.getView();
                    downloadsum=downloadsum+item.getDownload();
                    searchsum=searchsum+item.getSearch();
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(item.getCountry());
                    row.createCell(1).setCellValue(item.getCity());
                    row.createCell(2).setCellValue(item.getView());
                    row.createCell(3).setCellValue(item.getDownload());
                    row.createCell(4).setCellValue(item.getSearch());
                    i++;
                }
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue("Total");
                row.createCell(2).setCellValue(viewsum);
                row.createCell(3).setCellValue(downloadsum);
                row.createCell(4).setCellValue(searchsum);

            }

            // BreakUp by Type
            if (breakUpbyType_list != null && breakUpbyType_list.size() != 0) {
                Sheet sheet2 = workbook.createSheet(BreakUpbyType_sheet);
                Row headerRow2 = sheet2.createRow(0);
                // Create the font and set it to bold
                Font font = workbook.createFont();
                font.setBold(true); // Set the font to bold
                // Create a cell style and apply the font
                CellStyle headerCellStyle = workbook.createCellStyle();
                headerCellStyle.setFont(font);
                for (int col = 0; col < BreakUpbyType_HEADERs.length; col++) {
                    Cell cell = headerRow2.createCell(col);
                    cell.setCellValue(BreakUpbyType_HEADERs[col]);
                    cell.setCellStyle(headerCellStyle);
                }
                int rowIdx2 = 1;
                int i=1;
                int viewsum1=0;
                int downloadsum1=0;
                for (TrendingGeolocationsDTO item : breakUpbyType_list) {
                    viewsum1= viewsum1 + item.getView();
                    downloadsum1= downloadsum1 + item.getDownload();
                    Row row = sheet2.createRow(rowIdx2++);
                    row.createCell(0).setCellValue(item.getType());
                    row.createCell(1).setCellValue(item.getView());
                    row.createCell(2).setCellValue(item.getDownload());
                    i++;
                }
                Row row = sheet2.createRow(i);
                row.createCell(0).setCellValue("Total");
                row.createCell(1).setCellValue(viewsum1);
                row.createCell(2).setCellValue(downloadsum1);
            }

            // Tranding Items
            if (trendingItem_list != null && trendingItem_list.size() != 0) {

                // Create the font and set it to bold
                Font font = workbook.createFont();
                font.setBold(true); // Set the font to bold
                // Create a cell style and apply the font
                CellStyle headerCellStyle = workbook.createCellStyle();
                headerCellStyle.setFont(font);
                Sheet sheet3 = workbook.createSheet(TrendingItem_sheet);
                Row headerRow3 = sheet3.createRow(0);
                for (int col = 0; col < TrendingItem_HEADERs.length; col++) {
                    Cell cell = headerRow3.createCell(col);
                    cell.setCellValue(TrendingItem_HEADERs[col]);
                    cell.setCellStyle(headerCellStyle);
                }
                int rowIdx3 = 1;
                int ii = 1;
                int viewsum=0;
                int downloadsum=0;
                for (TrendingGeolocationsDTO item : trendingItem_list) {
                    viewsum=viewsum+item.getView();
                    downloadsum=downloadsum+item.getDownload();
                    Row row = sheet3.createRow(rowIdx3++);
                    row.createCell(0).setCellValue(ii);
                    row.createCell(1).setCellValue(item.getTitle());
                    row.createCell(2).setCellValue(item.getView());
                    row.createCell(3).setCellValue(item.getDownload());
                    ii++;
                }
                Row row = sheet3.createRow(ii);
                row.createCell(0).setCellValue(ii);
                row.createCell(1).setCellValue("Total");
                row.createCell(2).setCellValue(viewsum);
                row.createCell(3).setCellValue(downloadsum);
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
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}