/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.dspace.app.rest.converter.EventConverte;
import org.dspace.app.rest.model.*;
import org.dspace.app.rest.utils.*;
import org.dspace.content.Item;
import org.dspace.content.dto.DSpaceObjectCountDTO;
import org.dspace.content.service.EventService;
import org.dspace.content.service.ItemService;
import org.dspace.core.Context;
import org.dspace.eperson.EPerson;
import org.dspace.eperson.service.EPersonService;
import org.dspace.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayInputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@RestController
@RequestMapping("/api/" + ItemRest.CATEGORY + "/" + ItemRest.PLURAL_NAME
        + "/report")
public class WorkflowProcessItemReportController {
    private static final Logger log = LogManager.getLogger();
    @Autowired
    protected Utils utils;
    @Autowired
    public ItemService itemService;

    @Autowired
    public EPersonService ePersonService;

    @Autowired
    EventConverte eventConverte;

    @Autowired
    public EventService eventService;


    //ProductivityReport
    @RequestMapping(method = RequestMethod.GET, value = "/downloadItemReport")
    public ResponseEntity<Resource> downloadItem(HttpServletRequest request,
                                                 @Parameter(value = "startdate", required = true) String startdate,
                                                 @Parameter(value = "enddate", required = true) String enddate) {
        try {
            Context context = ContextUtil.obtainContext(request);
            String filename = "ProductivityReport.xlsx";
            List<Item> list = itemService.getDataTwoDateRangeDownload(context, startdate, enddate);
            //System.out.println("size" + list.size());
            List<ExcelDTO> listDTo = list.stream().map(i -> {
                String title = itemService.getMetadataFirstValue(i, "dc", "title", null, null);
                String type = itemService.getMetadataFirstValue(i, "casefile", "case", "typename", null);
                String issued = itemService.getMetadataFirstValue(i, "casefile", "case", "registrationyear", null);
                type = (type != null) ? type : "-";
                title = (title != null) ? title : "-";
                issued = (issued != null) ? issued : "-";
                String caseDetail = type + "/" + title + "/" + issued;
                String uploaddate = itemService.getMetadataFirstValue(i, "dc", "date", "accessioned", null);
                uploaddate = (uploaddate != null) ? uploaddate : "-";
                String uploadedby = i.getSubmitter().getEmail();
                String hierarchy = i.getOwningCollection().getName();
                String email = (context.getCurrentUser() != null) ? context.getCurrentUser().getEmail() : "-";
                return new ExcelDTO(title, type, issued, caseDetail, uploaddate, uploadedby, hierarchy, email);
            }).collect(Collectors.toList());

            ByteArrayInputStream in = ExcelHelper.tutorialsToExcel(listDTo);
            InputStreamResource file = new InputStreamResource(in);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(file);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

//Whatstranding TrandingReport
    @RequestMapping(method = RequestMethod.GET, value = "/downloadTrandingReport")
    public ResponseEntity<Resource> downloadTrandingReport(HttpServletRequest request,
                                                 @Parameter(value = "dateType", required = false) Integer dateType,
                                                 @Parameter(value = "type", required = false) String type,
                                                 @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid
                                                           ) {
        try {
            Context context = ContextUtil.obtainContext(request);
            String filename = "Trending_items_"+ DateUtils.getDateRange(dateType) +".xlsx";
            HashMap<String,List<TrendingGeolocationsDTO>> map=new HashMap<>();
               List<Object[]> listA = eventService.getMostViewBarchart(context, 256, dateType,null,type, UUID.fromString(collectionorcommunityid!=null?collectionorcommunityid:"fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
               List<TrendingGeolocationsDTO> listDTo = listA.stream().map(row -> {
                String country=(row[0] != null ? row[0].toString() : "Other");
                String view=(row[1] != null ? row[1].toString() : "0");
                String download=(row[2] != null ? row[2].toString() : "0");
                String search=(row[3] != null ? row[3].toString() : "0");
                String city=(row[5] != null ? row[5].toString() : "Other");
                return new TrendingGeolocationsDTO(country, city,Integer.parseInt(view), Integer.parseInt(download), Integer.parseInt(search));
            }).collect(Collectors.toList());
            map.put("A",listDTo);

            List<Object[]> listB = eventService.getTrendingTypeExeleData(context, 256, dateType,type, UUID.fromString(collectionorcommunityid!=null?collectionorcommunityid:"fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            List<TrendingGeolocationsDTO> listDTo2 = listB.stream().map(row -> {
                String trandingtype=(row[0] != null ? row[0].toString() : "-");
                String viewcount=(row[1] != null ? row[1].toString() : "0");
                String download=(row[2] != null ? row[2].toString() : "0");
                return new TrendingGeolocationsDTO(trandingtype,Integer.parseInt(viewcount),Integer.parseInt(download),0);
            }).collect(Collectors.toList());
            map.put("B",listDTo2);

            //List<Object[]> listC = eventService.getMostViewBarchart(context, 256, dateType,null,type, UUID.fromString(collectionorcommunityid!=null?collectionorcommunityid:"fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));

            List<DSpaceObjectCountDTO> listC = eventService.getTopViewItemCount(context, 256, dateType,10,type, UUID.fromString(collectionorcommunityid!=null?collectionorcommunityid:"fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            List<TrendingGeolocationsDTO> listDTo3 = listC.stream().map(row -> {
                int view=0;
                int download =0;
                String title=null;
                try {
                     title = (row.getTitle() != null ? row.getTitle() : "-");
                     view = eventService.getTotalViewCountByActionandItemandDateType(context, row.getDspaceobjectid(), 256, dateType, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
                     download = eventService.getTotalViewCountByActionandItemandDateType(context, row.getDspaceobjectid(), 4096, dateType, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
                }catch (Exception e){
                    e.printStackTrace();
                }
                return new TrendingGeolocationsDTO(title, view,download);
            }).collect(Collectors.toList());
            map.put("C",listDTo3);

            ByteArrayInputStream in = TrendingGeolocationExcelHelper.tutorialsToExcel(map);
            InputStreamResource file = new InputStreamResource(in);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(file);
        } catch (Exception e) {
          e.printStackTrace();
          return null;
        }
    }

    //Whatstranding Matricx Geolocation
    @RequestMapping(method = RequestMethod.GET, value = "/downloadTrandingMatricxGeolocation")
    public ResponseEntity<Resource> downloadTrandingMatricxGeolocation(HttpServletRequest request,
                                                           @Parameter(value = "dateType", required = false) Integer dateType,
                                                           @Parameter(value = "type", required = false) String type,
                                                           @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid
    ) {
        try {
            Context context = ContextUtil.obtainContext(request);
            String filename = "Trending_geolocation"+ DateUtils.getDateRange(dateType) +".xlsx";
            List<Object[]> listA = eventService.getMostViewBarchart(context, 256, dateType,null,type, UUID.fromString(collectionorcommunityid!=null?collectionorcommunityid:"fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            List<TrendingGeolocationsDTO> listDTo = listA.stream().map(row -> {
                String country=(row[0] != null ? row[0].toString() : "Other");
                String view=(row[1] != null ? row[1].toString() : "0");
                String download=(row[2] != null ? row[2].toString() : "0");
                String search=(row[3] != null ? row[3].toString() : "0");
                String city=(row[5] != null ? row[5].toString() : "Other");
                return new TrendingGeolocationsDTO(country, city,Integer.parseInt(view), Integer.parseInt(download), Integer.parseInt(search));
            }).collect(Collectors.toList());
            ByteArrayInputStream in = TrendingMatrixExcelHelper.trandingMatricsGeolocation(listDTo);
            InputStreamResource file = new InputStreamResource(in);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(file);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    //Whatstranding Matricx search
    @RequestMapping(method = RequestMethod.GET, value = "/downloadTrandingMatricxsearch")
    public ResponseEntity<Resource> downloadTrandingMatricxsearch(HttpServletRequest request,
                                                                       @Parameter(value = "dateType", required = false) Integer dateType,
                                                                       @Parameter(value = "type", required = false) String type, @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) {
        try {
            Context context = ContextUtil.obtainContext(request);
            String filename = "Trending_Search"+ DateUtils.getDateRange(dateType) +".xlsx";
            //Top 10 search..
            List<TopComunityDTO>  rests=null;
                List<Object[]> list = eventService.getTrendingSearches(context, 1024, dateType,10,type!=null?type:null,collectionorcommunityid!=null?UUID.fromString(collectionorcommunityid):null);
                  rests=list.stream().filter(d->d!=null&& d[0]!=null&&d[1]!=null).map(row -> {
                    TopComunityDTO responseDTO1 = new TopComunityDTO();
                    String s = (row[0] != null ? row[0].toString() : "Other");
                    responseDTO1.setName(s);
                    responseDTO1.setValue(row[1] != null ? row[1].toString() : "0");
                    return responseDTO1;
                }).collect(Collectors.toList());
            //TrandingMatricxsearchGeolocation
            List<Object[]> listA = eventService.getMostViewBarchart(context, 1024, dateType,null,type, UUID.fromString(collectionorcommunityid!=null?collectionorcommunityid:"fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            List<TrendingGeolocationsDTO> listDTo = listA.stream().map(row -> {
                String country=(row[0] != null ? row[0].toString() : "Other");
                String view=(row[1] != null ? row[1].toString() : "0");
                String download=(row[2] != null ? row[2].toString() : "0");
                String search=(row[3] != null ? row[3].toString() : "0");
                String city=(row[5] != null ? row[5].toString() : "Other");
                return new TrendingGeolocationsDTO(country, city,Integer.parseInt(view), Integer.parseInt(download), Integer.parseInt(search));
            }).collect(Collectors.toList());
            ByteArrayInputStream in = TrendingMatrixExcelHelper.trandingMatricsSearch(rests,listDTo);
            InputStreamResource file = new InputStreamResource(in);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(file);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }

    }


    //Whatstranding Type search
    @RequestMapping(method = RequestMethod.GET, value = "/downloadTrandingMatricxtype")
    public ResponseEntity<Resource> downloadTrandingMatricxtype(HttpServletRequest request,
                                                                  @Parameter(value = "dateType", required = false) Integer dateType,
                                                                  @Parameter(value = "type", required = false) String type, @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) {
        try {
            Context context = ContextUtil.obtainContext(request);
            String filename = "Trending_Type"+ DateUtils.getDateRange(dateType) +".xlsx";
            //Top 10 Trending_Type..
            List<Object[]> listB = eventService.getTrendingTypeExeleData(context, 256, dateType,type, UUID.fromString(collectionorcommunityid!=null?collectionorcommunityid:"fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            List<TrendingGeolocationsDTO> listDTo2 = listB.stream().map(row -> {
                String trandingtype=(row[0] != null ? row[0].toString() : "-");
                String viewcount=(row[1] != null ? row[1].toString() : "0");
                String download=(row[2] != null ? row[2].toString() : "0");
                return new TrendingGeolocationsDTO(trandingtype,Integer.parseInt(viewcount),Integer.parseInt(download),0);
            }).collect(Collectors.toList());
            ByteArrayInputStream in = TrendingMatrixExcelHelper.trandingMatricsGeolocationBytype(listDTo2);
            InputStreamResource file = new InputStreamResource(in);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(file);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }

    }


    //Whatstranding Matricx Ttranding Community
    @RequestMapping(method = RequestMethod.GET, value = "/downloadTrandingMatricxCommunity")
    public ResponseEntity<Resource> downloadTrandingMatricxCommunity(HttpServletRequest request,
                                                                  @Parameter(value = "dateType", required = false) Integer dateType,
                                                                  @Parameter(value = "type", required = false) String type, @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) {
        try {


            Context context = ContextUtil.obtainContext(request);
            String filename = "Trending_Communities_"+ DateUtils.getDateRange(dateType) +".xlsx";

            //Top 10 Community......
            List<TopComunityDTO>  rests=null;
            List<Object[]> list = eventService.getTrendingCommunity(context, 256, dateType,10,type!=null?type:null,collectionorcommunityid!=null?UUID.fromString(collectionorcommunityid):null);
            rests =list.stream().map(row -> {
                TopComunityDTO responseDTO1 = new TopComunityDTO();
                if(row[0]!=null){
                    responseDTO1.setName(row[0].toString()!=null?row[0].toString():"Other");
                    responseDTO1.setValue(row[1] != null ? row[1].toString() : "0");
                    return responseDTO1;
                }
                return null;
            }).collect(Collectors.toList());

            // TrandingMatricx Geolocation Community  .....

            List<Object[]> listA = eventService.getTrandingCommunityMap(context, 256, dateType, null, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"),null);
            List<TrendingGeolocationsDTO> listDTo = listA.stream().map(row -> {
                String country=(row[4] != null ? row[4].toString() : "Other");
                String view=(row[3] != null ? row[3].toString() : "0");
                String city=(row[0] != null ? row[0].toString() : "Other");
                return new TrendingGeolocationsDTO(country, city,Integer.parseInt(view), Integer.parseInt("0"), Integer.parseInt("0"));
            }).collect(Collectors.toList());
            ByteArrayInputStream in = TrendingMatrixExcelHelper.trandingMatricsCommunity(rests,listDTo);
            InputStreamResource file = new InputStreamResource(in);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(file);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e.getMessage(), e);
        }

    }


    //ProductivityReport
    @RequestMapping(method = RequestMethod.GET, value = "/downloadAuditReport")
    public ResponseEntity<Resource> downloadAuditReport(HttpServletRequest request,
                                                        @Parameter(value = "userID", required = false)UUID userID,
                                                        @Parameter(value = "stdate", required = false)String stdate,
                                                        @Parameter(value = "enddate", required = false)String enddate,
                                                        @Parameter(value = "action", required = false)Integer action,
                                                        @Parameter(value = "usertype", required = false)String usertype,
                                                        @Parameter(value = "schoolname", required = false)String schoolname,
                                                        @Parameter(value = "province", required = false)String province) {
        try {

            Context context = ContextUtil.obtainContext(request);
            Date startDate=null;
            Date endDate=null;
            EPerson ePerson = null;
            if(userID != null){
                ePerson=ePersonService.find(context,userID);
            }
            if (stdate != null && enddate != null){
                DateTimeFormatter formatter_1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDate local_date_1 = LocalDate.parse(stdate, formatter_1);
                LocalDate local_date_2 = LocalDate.parse(enddate, formatter_1);
                startDate = java.sql.Date.valueOf(local_date_1);
                endDate = java.sql.Date.valueOf(local_date_2);
                System.out.println(stdate);
                System.out.println(enddate);

            }
            if(action!=null) {
                action = getAction(action);
            }
            String filename = "downloadAuditReport.xlsx";
            List<Object[]> dspEvents= eventService.findAllByCurrentDate(context,null, null,startDate,endDate,ePerson,action,usertype,schoolname,province);

           // System.out.println("size" + dspEvents.size());
            List<EventRest> eventRests= dspEvents.stream().filter(Objects::nonNull).map(d -> {
                EventRest rest=null;
                try {
                    rest =eventConverte.convertbyDTO(d,context,utils.obtainProjection());
                } catch (Exception ex) {
                    ex.printStackTrace();
                    //System.out.println("error "+ex.getMessage());
                }
                return rest;
            }).filter(Objects::nonNull).collect(toList());

            ByteArrayInputStream in = ExcelHelper.tutorialsToExcelAuditReport(eventRests);
            InputStreamResource file = new InputStreamResource(in);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(file);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
    public static Integer getAction(Integer action){
        if(action==0){
            return org.dspace.event.Event.LOGIN;
        }else if(action==1){
            return org.dspace.event.Event.VIEW;
        }else if(action==2){
            return org.dspace.event.Event.SEARCH;
        }else if(action==3){
            return org.dspace.event.Event.DOWNLOAD;
        }else if(action==4){
            return org.dspace.event.Event.CREATE;
        }else if(action==5){
            return org.dspace.event.Event.MODIFY_METADATA;
        }else if(action==6){
            return org.dspace.event.Event.REMOVE;
        }else{
            return action;
        }
    }


}
