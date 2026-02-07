/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import org.dspace.app.rest.model.PageMasterRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.app.rest.utils.DateUtils;
import org.dspace.content.PageMaster;
import org.dspace.content.service.PageMasterService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.UUID;

@Component
public class PageMasterConverter extends DSpaceObjectConverter<PageMaster, PageMasterRest> {


    @Autowired
    PageMasterService pageMasterService;
    @Override
    public Class<PageMaster> getModelClass() {
        return PageMaster.class;
    }

    @Override
    protected PageMasterRest newInstance() {
        return new PageMasterRest();
    }


    @Override
    public PageMasterRest convert(PageMaster obj, Projection projection) {
        PageMasterRest rest = new PageMasterRest();
        if (!DateUtils.isNullOrEmptyOrBlank(obj.getMastername())) {
            rest.setMastername(obj.getMastername());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(obj.getID().toString())) {
            rest.setUuid(obj.getID().toString());
        }
        return rest;
    }

    public PageMaster convert(PageMaster PageMaster, PageMasterRest PageMasterRest) {
        if (!DateUtils.isNullOrEmptyOrBlank(PageMasterRest.getMastername())) {
            PageMaster.setMastername(PageMasterRest.getMastername());
        }
        return PageMaster;
    }
    public PageMaster convertByService(Context context, PageMasterRest rest) throws SQLException {
        if (rest!=null&&rest.getId()!=null) {
           return pageMasterService.find(context, UUID.fromString(rest.getId()));
        }
        return null;
    }

}
