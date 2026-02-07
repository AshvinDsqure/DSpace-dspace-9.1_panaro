/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import org.dspace.app.rest.Parameter;
import org.dspace.app.rest.SearchRestMethod;
import org.dspace.app.rest.converter.PageDetailConverter;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.BookMarkRest;
import org.dspace.app.rest.model.PageDetailRest;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.PageDetail;
import org.dspace.content.PageMaster;
import org.dspace.content.service.PageDetailService;
import org.dspace.content.service.PageMasterService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * This is the repository responsible to manage Item Rest object
 *
 * @author ashvinmajethiya
 */
@Component(PageDetailRest.CATEGORY + "." + PageDetailRest.PLURAL_NAME)
public class PageDetailRepository extends DSpaceObjectRestRepository<PageDetail, PageDetailRest> {

    @Autowired
    private PageDetailService pageDetailService;

    @Autowired
    private PageMasterService pageMasterService;

    @Autowired
    PageDetailConverter pageDetailConverter;


    public PageDetailRepository(PageDetailService dso) {
        super(dso);
    }

    @Override
    protected PageDetailRest createAndReturn(Context context)
            throws AuthorizeException {
        // this need to be revisited we should receive an EPersonRest as input
        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        ObjectMapper mapper = new ObjectMapper();
        PageDetailRest PageDetailRest = null;
        PageDetail PageDetail = null;
        try {
            PageDetailRest = mapper.readValue(req.getInputStream(), PageDetailRest.class);
            PageDetail = createPageDetailFromRestObject(context, PageDetailRest);

        } catch (Exception e1) {
            e1.printStackTrace();
            throw new UnprocessableEntityException("error parsing the body... maybe this is not the right error code");
        }
        return pageDetailConverter.convert(PageDetail, utils.obtainProjection());
    }


    private PageDetail createPageDetailFromRestObject(Context context, PageDetailRest rest) throws AuthorizeException {
        PageDetail obj = new PageDetail();
        try {
            obj =  pageDetailConverter.convert(context,obj,rest);
            if(obj.getPagemaster()!=null&&obj.getPagemaster().getMastername()!=null) {
                int total = pageDetailService.countfindByMasterName(context, obj.getPagemaster().getID().toString());
                int index=total+1;
                obj.setIndex(index);
            }
            pageDetailService.create(context, obj);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return obj;
    }

    @Override
    protected PageDetailRest put(Context context, HttpServletRequest request, String apiCategory, String model, UUID id,
                                 JsonNode jsonNode) throws SQLException, AuthorizeException {
        ObjectMapper mapper = new ObjectMapper();
      try {
          PageDetailRest rest = mapper.readValue(jsonNode.toString(), PageDetailRest.class);
          PageDetailRest rests = null;
          PageDetail wflowProcessMaster = pageDetailService.find(context, id);
          if (wflowProcessMaster == null) {
              System.out.println("PageDetailRest id ::: is Null  PageDetailRest tye null" + id);
              throw new ResourceNotFoundException("PageDetailRest  field with id: " + id + " not found");
          }
          wflowProcessMaster= pageDetailConverter.convert(context, wflowProcessMaster, rest);
          pageDetailService.update(context, wflowProcessMaster);
          rests = pageDetailConverter.convert(wflowProcessMaster, utils.obtainProjection());
          context.commit();
          return rests;
      }catch (Exception e){
          e.printStackTrace();
          throw new RuntimeException(e.getMessage(), e);
      }
    }


    @Override
    public PageDetailRest findOne(Context context, UUID uuid) {
        PageDetailRest PageDetailRest = null;
        try {
            Optional<PageDetail> PageDetail = Optional.ofNullable(pageDetailService.find(context, uuid));
            if (PageDetail.isPresent()) {

                PageDetailRest = pageDetailConverter.convert(PageDetail.get(), utils.obtainProjection());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return PageDetailRest;
    }

    @Override
    public Page<PageDetailRest> findAll(Context context, Pageable pageable)  {
       try {
           int total = pageDetailService.countRows(context);
           List<PageDetail> PageDetails = pageDetailService.findAll(context);
           return converter.toRestPage(PageDetails, pageable, total, utils.obtainProjection());
       }catch (Exception e){
           e.printStackTrace();
           throw new RuntimeException(e.getMessage());
       }
    }

    protected void delete(Context context, UUID id) throws AuthorizeException {

        PageDetail wflowProcessMaster = null;
        try {
            wflowProcessMaster = pageDetailService.find(context, id);
            if (wflowProcessMaster == null) {
                throw new ResourceNotFoundException(PageDetailRest.CATEGORY + "." + PageDetailRest.NAME +
                        " with id: " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        try {
            pageDetailService.delete(context, wflowProcessMaster);
            context.commit();
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
    @SearchRestMethod(name = "findByType")
    public Page<PageDetailRest> findByStartDateAndEndDate(
            @Parameter(value = "type", required = true) String type,
            Pageable pageable) {
        try {
            Context context = obtainContext();
            List<PageDetail> workFlowProcessMasterValueRests=null;
            PageMaster master = pageMasterService.findByName(context, type);
            if (master != null) {
                type = master.getID().toString();
            }
            int total = pageDetailService.countfindByMasterName(context, type);
            workFlowProcessMasterValueRests = pageDetailService.findByMasterName(context, type, Math.toIntExact(pageable.getOffset()), Math.toIntExact(pageable.getPageSize()));
            List<PageDetailRest>transformedList = workFlowProcessMasterValueRests.stream().map(f -> {
                return pageDetailConverter.convert(f, utils.obtainProjection());
            }).collect(Collectors.toList());

            return new PageImpl(transformedList, pageable, total);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Class<PageDetailRest> getDomainClass() {
        return null;
    }
}
