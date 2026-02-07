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
import org.dspace.app.rest.model.CiteTionExcelDTO;
import org.dspace.content.Item;
import org.dspace.content.MetadataValue;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CitationExcelExporter {


    public static List<CiteTionExcelDTO> getFilterMetadata(Item i) {
        List<MetadataValue> citations=i.getMetadata();
        String collection=i.getOwningCollection().getName();
        List<CiteTionExcelDTO> list = new ArrayList<>();
        CiteTionExcelDTO citeTionExcelDTO=citeTionExcelDTO= new CiteTionExcelDTO();;
        for (MetadataValue metadataValue : citations) {
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("title")) {
                citeTionExcelDTO.setTitle(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("contributor")) {
                citeTionExcelDTO.setAuthor(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("date")) {
                citeTionExcelDTO.setDate(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("description")) {
                citeTionExcelDTO.setDescription(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("identifier")) {
                citeTionExcelDTO.setIdentifier(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("language")) {
                citeTionExcelDTO.setLanguage(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("link")) {
                citeTionExcelDTO.setLink(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("location")) {
                citeTionExcelDTO.setLocation(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("organization")) {
                citeTionExcelDTO.setOrganization(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("source")) {
                citeTionExcelDTO.setSource(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("subject")) {
                citeTionExcelDTO.setSubject(metadataValue.getValue());
            }
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("type")) {
                citeTionExcelDTO.setType(metadataValue.getValue());
            }
            //addnew
            //collaction
            if (collection!=null) {
                citeTionExcelDTO.setType(collection);
            }
            //dc.bibliographicCitation.issue
            if (getMetadataValue(metadataValue,"dc","bibliographicCitation","issue") != null) {
                citeTionExcelDTO.setDc_bibliographicCitation_issue(metadataValue.getValue());
            }
            //dc.bibliographicCitation.title[en_US]
            if (getMetadataValue(metadataValue,"dc","bibliographicCitation","title")!=null) {
                citeTionExcelDTO.setDc_bibliographicCitation_title(metadataValue.getValue());
            }
            //dc.bibliographicCitation.volume[en_US]
            if (getMetadataValue(metadataValue,"dc","bibliographicCitation","volume")!=null) {
                citeTionExcelDTO.setDc_bibliographicCitation_volume(metadataValue.getValue());
            }
            //dc.contributor.author
            if (getMetadataValue(metadataValue,"dc","contributor","author")!=null) {
                citeTionExcelDTO.setDc_contributor_author(metadataValue.getValue());
            }
            //dc.coverage.spatial[en_US]
            if (getMetadataValue(metadataValue,"dc","coverage","spatial")!=null) {
                citeTionExcelDTO.setDc_coverage_spatial(metadataValue.getValue());
            }
            //dc.date.issued
            if (getMetadataValue(metadataValue,"dc","date","issued")!=null) {
                citeTionExcelDTO.setDc_date_issued(metadataValue.getValue());
            }
            //dc.description.abstract
            if (getMetadataValue(metadataValue,"dc","description","abstract")!=null) {
                citeTionExcelDTO.setDc_description_abstract(metadataValue.getValue());
            }
            //dc.description.refereed[en_US]
            if (getMetadataValue(metadataValue,"dc","description","refereed")!=null) {
                citeTionExcelDTO.setDc_description_refereed(metadataValue.getValue());
            }
            //dc.description.status[en_US]
            if (getMetadataValue(metadataValue,"dc","description","status")!=null) {
                citeTionExcelDTO.setDc_description_status(metadataValue.getValue());
            }
            //dc.format.pagerange[en_US]
            if (getMetadataValue(metadataValue,"dc","format","pagerange")!=null) {
                citeTionExcelDTO.setDc_format_pagerange(metadataValue.getValue());
            }
            //dc.identifier.doi
            if (getMetadataValue(metadataValue,"dc","identifier","doi")!=null) {
                citeTionExcelDTO.setDc_identifier_doi(metadataValue.getValue());
            }
            //dc.identifier.uri
            if (getMetadataValue(metadataValue,"dc","identifier","uri")!=null) {
                citeTionExcelDTO.setDc_identifier_uri(metadataValue.getValue());
            }
            //dc.language.iso[en_US]
            if (getMetadataValue(metadataValue,"dc","language","iso")!=null) {
                citeTionExcelDTO.setDc_language_iso(metadataValue.getValue());
            }
            //dc.relation.uri[en_US]
            if (getMetadataValue(metadataValue,"dc","relation","uri")!=null) {
                citeTionExcelDTO.setDc_relation_uri(metadataValue.getValue());
            }
            //dc.rights.uri[*]
            if (getMetadataValue(metadataValue,"dc","rights","uri")!=null) {
                citeTionExcelDTO.setDc_rights_uri(metadataValue.getValue());
            }
            //dc.rights[*]
            if (getMetadataValue(metadataValue,"dc","rights",null)!=null) {
                citeTionExcelDTO.setDc_rights(metadataValue.getValue());
            }
            //dc.subject.other[en_US]
            if (getMetadataValue(metadataValue,"dc","subject","other")!=null) {
                citeTionExcelDTO.setDc_subject_other(metadataValue.getValue());
            }
            //dc.title[en_US]
            if (getMetadataValue(metadataValue,"dc","title",null)!=null) {
                citeTionExcelDTO.setDc_title(metadataValue.getValue());
            }
            //dc.type[en_US]
            if (getMetadataValue(metadataValue,"dc","type",null)!=null) {
                citeTionExcelDTO.setDc_type(metadataValue.getValue());
            }
            //html.description.abstract[en_US]
            if (getMetadataValue(metadataValue,"dc","description","abstract")!=null) {
                citeTionExcelDTO.setHtml_description_abstract(metadataValue.getValue());
            }
            //refterms.dateFOA
            if (getMetadataValue(metadataValue,"refterms","dateFOA",null)!=null) {
                citeTionExcelDTO.setRefterms_dateFOA(metadataValue.getValue());
            }
        }
        list.add(citeTionExcelDTO);
        return list;
    }

    public static  String  getMetadataValue(MetadataValue metadataValue,String schema,String element,String qualifier){
        if(schema!=null&&element!=null&&qualifier!=null) {
            if (metadataValue.getMetadataField() != null
                    && metadataValue.getMetadataField().getMetadataSchema() != null
                    && metadataValue.getMetadataField().getMetadataSchema().getName().equalsIgnoreCase(schema)
                    && metadataValue.getMetadataField().getElement() != null
                    && metadataValue.getMetadataField().getElement().equalsIgnoreCase(element)
                    && metadataValue.getMetadataField().getQualifier() != null
                    && metadataValue.getMetadataField().getQualifier().equalsIgnoreCase(qualifier)) {
                return metadataValue.getValue();
            }
        }else if(schema!=null&&element!=null){
            if (metadataValue.getMetadataField() != null
                    && metadataValue.getMetadataField().getMetadataSchema() != null
                    && metadataValue.getMetadataField().getMetadataSchema().getName().equalsIgnoreCase(schema)
                    && metadataValue.getMetadataField().getElement() != null
                    && metadataValue.getMetadataField().getElement().equalsIgnoreCase(element)) {
                return metadataValue.getValue();
            }
        }
        return null;
    }

    public static void exportCitationsToExcel(List<CiteTionExcelDTO> citations, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {


            //
            // Create a CellStyle with a background color
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            style.setFont(font);
            style.setFillForegroundColor(IndexedColors.BLACK.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);


            Sheet sheet = workbook.createSheet("Citations");
            // Create headers
            Row headerRow = sheet.createRow(0);

            headerRow.createCell(0).setCellValue("id");
            headerRow.createCell(1).setCellValue("collection");
            headerRow.createCell(2).setCellValue("dc.bibliographicCitation.issue[en_US]");
            headerRow.createCell(3).setCellValue("dc.bibliographicCitation.title[en_US]");
            headerRow.createCell(4).setCellValue("dc.bibliographicCitation.volume[en_US]\n");
            headerRow.createCell(5).setCellValue("dc.contributor.author");
            headerRow.createCell(6).setCellValue("dc.coverage.spatial[en_US]");
            headerRow.createCell(7).setCellValue("dc.date.issued");
            headerRow.createCell(8).setCellValue("dc.description.abstract");
            headerRow.createCell(9).setCellValue("dc.description.refereed[en_US]");
            headerRow.createCell(10).setCellValue("dc.description.status[en_US]");
            headerRow.createCell(11).setCellValue("dc.format.pagerange[en_US]");
            headerRow.createCell(12).setCellValue("dc.identifier.doi");
            headerRow.createCell(13).setCellValue("dc.identifier.uri");
            headerRow.createCell(14).setCellValue("dc.language.iso[en_US]");
            headerRow.createCell(15).setCellValue("dc.relation.uri[en_US]");
            headerRow.createCell(16).setCellValue("dc.rights.uri[*]");
            headerRow.createCell(17).setCellValue("dc.rights[*]");
            headerRow.createCell(18).setCellValue("dc.subject.other[en_US]");
            headerRow.createCell(19).setCellValue("dc.title[en_US]");
            headerRow.createCell(20).setCellValue("dc.type[en_US]");
            headerRow.createCell(21).setCellValue("html.description.abstract[en_US]");
            headerRow.createCell(22).setCellValue("refterms.dateFOA");

//            for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
//                headerRow.getCell(i).setCellStyle(style);
//            }

            // Populate data
            for (int i = 0; i < citations.size(); i++) {
                Integer index=i+1;
                Row row = sheet.createRow(index);
                CiteTionExcelDTO citeTionExcelDTO = citations.get(i);
                row.createCell(0).setCellValue((index != null) ? index : 0);
                row.createCell(1).setCellValue((citeTionExcelDTO.getCollection() != null) ? citeTionExcelDTO.getCollection() : "-");
                row.createCell(2).setCellValue((citeTionExcelDTO.getDc_bibliographicCitation_issue() != null) ? citeTionExcelDTO.getDc_bibliographicCitation_issue() : "-");
                row.createCell(3).setCellValue((citeTionExcelDTO.getDc_bibliographicCitation_title() != null) ? citeTionExcelDTO.getDc_bibliographicCitation_title() : "-");
                row.createCell(4).setCellValue((citeTionExcelDTO.getDc_bibliographicCitation_volume() != null) ? citeTionExcelDTO.getDc_bibliographicCitation_volume() : "-");
                row.createCell(5).setCellValue((citeTionExcelDTO.getDc_contributor_author() != null) ? citeTionExcelDTO.getDc_contributor_author() : "-");
                row.createCell(6).setCellValue((citeTionExcelDTO.getDc_coverage_spatial() != null) ? citeTionExcelDTO.getDc_coverage_spatial() : "-");
                row.createCell(7).setCellValue((citeTionExcelDTO.getDc_date_issued() != null) ? citeTionExcelDTO.getDc_date_issued() : "-");
                row.createCell(8).setCellValue((citeTionExcelDTO.getDc_description_abstract() != null) ? citeTionExcelDTO.getDc_description_abstract() : "-");
                row.createCell(9).setCellValue((citeTionExcelDTO.getDc_description_refereed() != null) ? citeTionExcelDTO.getDc_description_refereed() : "-");
                row.createCell(10).setCellValue((citeTionExcelDTO.getDc_description_status() != null) ? citeTionExcelDTO.getDc_description_status() : "-");
                row.createCell(11).setCellValue((citeTionExcelDTO.getDc_format_pagerange() != null) ? citeTionExcelDTO.getDc_format_pagerange() : "-");
                row.createCell(12).setCellValue((citeTionExcelDTO.getDc_identifier_doi() != null) ? citeTionExcelDTO.getDc_identifier_doi() : "-");
                row.createCell(13).setCellValue((citeTionExcelDTO.getDc_identifier_uri() != null) ? citeTionExcelDTO.getDc_identifier_uri() : "-");
                row.createCell(14).setCellValue((citeTionExcelDTO.getDc_language_iso() != null) ? citeTionExcelDTO.getDc_language_iso() : "-");
                row.createCell(15).setCellValue((citeTionExcelDTO.getDc_relation_uri() != null) ? citeTionExcelDTO.getDc_relation_uri() : "-");
                row.createCell(16).setCellValue((citeTionExcelDTO.getDc_rights_uri() != null) ? citeTionExcelDTO.getDc_rights_uri() : "-");
                row.createCell(17).setCellValue((citeTionExcelDTO.getDc_rights() != null) ? citeTionExcelDTO.getDc_rights() : "-");
                row.createCell(18).setCellValue((citeTionExcelDTO.getDc_subject_other() != null) ? citeTionExcelDTO.getDc_subject_other() : "-");
                row.createCell(19).setCellValue((citeTionExcelDTO.getDc_title() != null) ? citeTionExcelDTO.getDc_title() : "-");
                row.createCell(20).setCellValue((citeTionExcelDTO.getDc_type() != null) ? citeTionExcelDTO.getDc_type() : "-");
                row.createCell(21).setCellValue((citeTionExcelDTO.getHtml_description_abstract() != null) ? citeTionExcelDTO.getHtml_description_abstract() : "-");
                row.createCell(22).setCellValue((citeTionExcelDTO.getRefterms_dateFOA() != null) ? citeTionExcelDTO.getRefterms_dateFOA() : "-");
            }
            // Write the workbook content to a file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
