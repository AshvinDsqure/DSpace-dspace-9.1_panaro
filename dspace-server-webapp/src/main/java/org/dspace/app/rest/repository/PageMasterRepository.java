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
import org.dspace.app.rest.SearchRestMethod;
import org.dspace.app.rest.converter.PageMasterConverter;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.PageMasterRest;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.PageMaster;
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
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * This is the repository responsible to manage Item Rest object
 *
 * @author ashvinmajethiya
 */
@Component(PageMasterRest.CATEGORY + "." + PageMasterRest.PLURAL_NAME)
public class PageMasterRepository extends DSpaceObjectRestRepository<PageMaster, PageMasterRest> {

    @Autowired
    private PageMasterService PageMasterService;

    @Autowired
    PageMasterConverter PageMasterConverter;


    public PageMasterRepository(PageMasterService dso) {
        super(dso);
    }

    @Override
    protected PageMasterRest createAndReturn(Context context)
            throws AuthorizeException {
        // this need to be revisited we should receive an EPersonRest as input
        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        ObjectMapper mapper = new ObjectMapper();
        PageMasterRest PageMasterRest = null;
        PageMaster PageMaster = null;
        try {
            PageMasterRest = mapper.readValue(req.getInputStream(), PageMasterRest.class);
            PageMaster = createPageMasterFromRestObject(context, PageMasterRest);
        } catch (Exception e1) {
            e1.printStackTrace();
            throw new UnprocessableEntityException("error parsing the body... maybe this is not the right error code");
        }
        return converter.toRest(PageMaster, utils.obtainProjection());
    }
    private PageMaster createPageMasterFromRestObject(Context context, PageMasterRest PageMasterRest) throws AuthorizeException {
        PageMaster PageMaster = new PageMaster();
        try {
            if (PageMasterRest.getMastername() != null) {
                PageMaster PageMaster1 = PageMasterService.findByName(context, PageMasterRest.getMastername());
                if (PageMaster1 != null) {
                    throw new RuntimeException("Master Name  All Ready Added.");
                }
            }
            PageMaster.setMastername(PageMasterRest.getMastername());
            PageMasterService.create(context, PageMaster);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return PageMaster;
    }

    @Override
    protected PageMasterRest put(Context context, HttpServletRequest request, String apiCategory, String model, UUID id,
                                 JsonNode jsonNode) throws SQLException, AuthorizeException {


        PageMasterRest PageMasterRest = new Gson().fromJson(jsonNode.toString(), PageMasterRest.class);
        PageMaster wflowProcessMaster = PageMasterService.find(context, id);
        if (wflowProcessMaster == null) {
            System.out.println("PageMasterRest id ::: is Null  PageMasterRest tye null" + id);
            throw new ResourceNotFoundException("PageMasterRest  field with id: " + id + " not found");
        }
        wflowProcessMaster.setMastername(PageMasterRest.getMastername());
        PageMasterService.update(context, wflowProcessMaster);
        context.commit();
        return converter.toRest(wflowProcessMaster, utils.obtainProjection());
    }

    @PreAuthorize("hasPermission(#id, 'ITEM', 'READ')")
    @Override
    public PageMasterRest findOne(Context context, UUID uuid) {
        PageMasterRest PageMasterRest = null;
        try {
            Optional<PageMaster> PageMaster = Optional.ofNullable(PageMasterService.find(context, uuid));
            if (PageMaster.isPresent()) {
                PageMasterRest = PageMasterConverter.convert(PageMaster.get(), utils.obtainProjection());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return PageMasterRest;
    }

    @PreAuthorize("hasPermission(#id, 'ITEM', 'READ')")
    public Page<PageMasterRest> findAll(Context context, Pageable pageable)  {
        try {
            int total = PageMasterService.countRows(context);
            List<PageMaster> PageMasters = PageMasterService.findAll(context);
            List<PageMasterRest> transformedList = PageMasters.stream().map(f -> {
                return PageMasterConverter.convert(f, utils.obtainProjection());
            }).sorted(Comparator.comparing(PageMasterRest::getMastername, String.CASE_INSENSITIVE_ORDER)).collect(Collectors.toList());
            return new PageImpl(transformedList, pageable, total);
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
    }

    protected void delete(Context context, UUID id) throws AuthorizeException {

        PageMaster wflowProcessMaster = null;
        try {
            wflowProcessMaster = PageMasterService.find(context, id);
            if (wflowProcessMaster == null) {
                throw new ResourceNotFoundException(PageMasterRest.CATEGORY + "." + PageMasterRest.NAME +
                        " with id: " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        try {
            PageMasterService.delete(context, wflowProcessMaster);
            context.commit();
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
    @SearchRestMethod(name = "getPageMaster")
    public Page<PageMasterRest> getPagemaster(Pageable pageable) throws SQLException {

        try {
            Context context = obtainContext();
            int total = PageMasterService.countRows(context);
            List<PageMaster> PageMasters = PageMasterService.findAll(context);
            List<PageMasterRest> transformedList = PageMasters.stream().map(f -> {
                return PageMasterConverter.convert(f, utils.obtainProjection());
            }).sorted(Comparator.comparing(PageMasterRest::getMastername,String.CASE_INSENSITIVE_ORDER)).collect(Collectors.toList());
            return new PageImpl(transformedList, pageable, total);
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Class<PageMasterRest> getDomainClass() {
        return null;
    }
}
