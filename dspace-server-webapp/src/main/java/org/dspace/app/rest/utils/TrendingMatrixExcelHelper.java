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
import org.dspace.app.rest.model.TopComunityDTO;
import org.dspace.app.rest.model.TrendingGeolocationsDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class TrendingMatrixExcelHelper {

    public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static String[] BreakUpbyGeolocations_HEADERs = {
            "Country",
            "City",
            "View",
            "Download",
            "Search"
    };
    static String[] BreakUpbyGeolocationssearch_HEADERs = {
            "Country",
            "City",
            "Search"
    };
    static String[] TOP10TRENDING_COMMUNITY = {
            "TOP 10 Trending Communities",
            "Views",
    };
    static String[] TRENDING_COMMUNITY_GEOLOCATION = {
            "Country",
            "City",
            "Views"
    };
    static String[] TOPTENTRAENDINGSERCH_Header = {
            "Top 10 Trending Search Query",
            "Search Count"
    };
    static String[] BreakUpbyType_HEADERs = {
            "Type",
            "View",
            "Download"
    };

    static String BreakUpbyGeolocations_sheet = "BreakUp by Geolocations";
    static String TOPTENTRAENDINGSERCH_sheet = "Top 10 Trending Search";
    static String BreakUpbyType_sheet = "BreakUp by Type";
    static String TOP10TRENDING_COMMUNITY_sheet = "TOP 10 Trending Communities";


    //Trending Item

    public static ByteArrayInputStream trandingMatricsGeolocation(List<TrendingGeolocationsDTO> list) {

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            //BreakUp by Geolocations
            if (list != null) {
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
                int viewsum = 0;
                int downloadsum = 0;
                int searchsum = 0;
                for (TrendingGeolocationsDTO item : list) {
                    viewsum = viewsum + item.getView();
                    downloadsum = downloadsum + item.getDownload();
                    searchsum = searchsum + item.getSearch();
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


    public static ByteArrayInputStream trandingMatricsGeolocationBytype(List<TrendingGeolocationsDTO> list) {

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            //BreakUp by Geolocations
            if (list != null) {
                // Create the font and set it to bold
                Font font = workbook.createFont();
                font.setBold(true); // Set the font to bold
                // Create a cell style and apply the font
                CellStyle headerCellStyle = workbook.createCellStyle();
                headerCellStyle.setFont(font);
                Sheet sheet = workbook.createSheet(BreakUpbyType_sheet);
                Row headerRow = sheet.createRow(0);
                for (int col = 0; col < BreakUpbyType_HEADERs.length; col++) {
                    Cell cell = headerRow.createCell(col);
                    cell.setCellValue(BreakUpbyType_HEADERs[col]);
                    cell.setCellStyle(headerCellStyle);
                }
                int rowIdx = 1;
                int i = 1;
                int viewsum = 0;
                int downloadsum = 0;
                for (TrendingGeolocationsDTO item : list) {
                    viewsum = viewsum + item.getView();
                    downloadsum = downloadsum + item.getDownload();
                    //searchsum = searchsum + item.getSearch();
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(item.getType());
                    row.createCell(1).setCellValue(item.getView());
                    row.createCell(2).setCellValue(item.getDownload());
                    i++;
                }
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue("Total");
                row.createCell(1).setCellValue(viewsum);
                row.createCell(2).setCellValue(downloadsum);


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


    public static ByteArrayInputStream trandingMatricsSearch(List<TopComunityDTO> toptansearchlist,List<TrendingGeolocationsDTO> trendingGeolocationsSerach) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            //BreakUp by TOPTENTRAENDINGSERCH
            if (toptansearchlist != null) {
                // Create the font and set it to bold
                Font font = workbook.createFont();
                font.setBold(true); // Set the font to bold
                // Create a cell style and apply the font
                CellStyle headerCellStyle = workbook.createCellStyle();
                headerCellStyle.setFont(font);
                Sheet sheet = workbook.createSheet(TOPTENTRAENDINGSERCH_sheet);
                Row headerRow = sheet.createRow(0);
                for (int col = 0; col < TOPTENTRAENDINGSERCH_Header.length; col++) {
                    Cell cell = headerRow.createCell(col);
                    cell.setCellValue(TOPTENTRAENDINGSERCH_Header[col]);
                    cell.setCellStyle(headerCellStyle);
                }
                int rowIdx = 1;
                int i = 1;
                int searchcount = 0;
                for (TopComunityDTO item : toptansearchlist) {
                    searchcount = searchcount + Integer.parseInt(item.getValue());
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(item.getName());
                    row.createCell(1).setCellValue(Integer.parseInt(item.getValue()));
                    i++;
                }
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue("Total");
                row.createCell(1).setCellValue(searchcount);
            }
            if (trendingGeolocationsSerach != null) {
                Sheet sheet = workbook.createSheet(BreakUpbyGeolocations_sheet);
                Row headerRow = sheet.createRow(0);
                for (int col = 0; col < BreakUpbyGeolocationssearch_HEADERs.length; col++) {
                    Cell cell = headerRow.createCell(col);
                    cell.setCellValue(BreakUpbyGeolocationssearch_HEADERs[col]);
                }
                int rowIdx = 1;
                int i = 1;
                int searchcount = 0;
                for (TrendingGeolocationsDTO item : trendingGeolocationsSerach) {
                    searchcount = searchcount + item.getSearch();
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(item.getCountry());
                    row.createCell(1).setCellValue(item.getCity());
                    row.createCell(2).setCellValue(item.getSearch());
                    i++;
                }
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue("Total");
                row.createCell(2).setCellValue(searchcount);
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

    public static ByteArrayInputStream trandingMatricsCommunity(List<TopComunityDTO> toptantrendingcommunitylist,List<TrendingGeolocationsDTO> trendingGeolocationsSerach) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            //BreakUp by toptantrendingcommunitylist
            if (toptantrendingcommunitylist != null) {
                // Create the font and set it to bold
                Font font = workbook.createFont();
                font.setBold(true); // Set the font to bold
                // Create a cell style and apply the font
                CellStyle headerCellStyle = workbook.createCellStyle();
                headerCellStyle.setFont(font);
                Sheet sheet = workbook.createSheet(TOP10TRENDING_COMMUNITY_sheet);
                Row headerRow = sheet.createRow(0);
                for (int col = 0; col < TOP10TRENDING_COMMUNITY.length; col++) {
                    Cell cell = headerRow.createCell(col);
                    cell.setCellValue(TOP10TRENDING_COMMUNITY[col]);
                    cell.setCellStyle(headerCellStyle);
                }
                int rowIdx = 1;
                int i = 1;
                int searchcount = 0;
                for (TopComunityDTO item : toptantrendingcommunitylist) {
                    searchcount = searchcount + Integer.parseInt(item.getValue());
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(item.getName());
                    row.createCell(1).setCellValue(Integer.parseInt(item.getValue()));
                    i++;
                }
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue("Total");
                row.createCell(1).setCellValue(searchcount);
            }
            //toptantrendingcommunitylist BreakUpbyGeolocations_sheet

            if (trendingGeolocationsSerach != null) {
                Sheet sheet = workbook.createSheet(BreakUpbyGeolocations_sheet);
                Row headerRow = sheet.createRow(0);
                for (int col = 0; col < TRENDING_COMMUNITY_GEOLOCATION.length; col++) {
                    Cell cell = headerRow.createCell(col);
                    cell.setCellValue(TRENDING_COMMUNITY_GEOLOCATION[col]);
                }
                int rowIdx = 1;
                int i = 1;
                int viewcount = 0;
                for (TrendingGeolocationsDTO item : trendingGeolocationsSerach) {
                    viewcount = viewcount + item.getView();
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(item.getCountry());
                    row.createCell(1).setCellValue(item.getCity());
                    row.createCell(2).setCellValue(item.getView());
                    i++;
                }
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue("Total");
                row.createCell(2).setCellValue(viewcount);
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


}