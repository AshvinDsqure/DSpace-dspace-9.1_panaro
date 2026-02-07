/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import org.dspace.app.rest.model.PageDetailRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.app.rest.utils.DateUtils;
import org.dspace.content.PageDetail;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.SQLException;

@Component
public class PageDetailConverter extends DSpaceObjectConverter<PageDetail, PageDetailRest> {


    @Autowired
    PageMasterConverter pageMasterConverter;

    @Override
    public Class<PageDetail> getModelClass() {
        return PageDetail.class;
    }

    @Override
    protected PageDetailRest newInstance() {
        return new PageDetailRest();
    }

    @Override
    public PageDetailRest convert(PageDetail obj, Projection projection) {
        PageDetailRest rest = new PageDetailRest();
        if (!DateUtils.isNullOrEmptyOrBlank(obj.getTexteditor())) {
            rest.setTexteditor(obj.getTexteditor());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(obj.getStatus())) {
            rest.setStatus(obj.getStatus());
        }
        if (obj.getIndex()!=null) {
            rest.setIndex(obj.getIndex());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(obj.getID().toString())) {
            rest.setUuid(obj.getID().toString());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(obj.getQuestion())) {
            rest.setQuestion(obj.getQuestion());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(obj.getAnswers())) {
            rest.setAnswers(obj.getAnswers());
        }
        if(obj.getPagemaster()!=null){
            rest.setPagemasterRest(pageMasterConverter.convert(obj.getPagemaster(),projection));
        }
        rest.setIsdelete(obj.getIsdelete());
        return rest;
    }
    public PageDetail convert(Context context, PageDetail obj, PageDetailRest rest) throws SQLException {
        if (!DateUtils.isNullOrEmptyOrBlank(rest.getTexteditor())) {
            obj.setTexteditor(rest.getTexteditor());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(rest.getStatus())) {
            obj.setStatus(rest.getStatus());
        }
        if (rest.getIndex()!=null) {
            obj.setIndex(rest.getIndex());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(rest.getQuestion())) {
            obj.setQuestion(rest.getQuestion());
        }
        if (!DateUtils.isNullOrEmptyOrBlank(rest.getAnswers())) {
            obj.setAnswers(rest.getAnswers());
        }
        if(rest.getPagemasterRest()!=null){
            obj.setPagemaster(pageMasterConverter.convertByService(context,rest.getPagemasterRest()));
        }
        return obj;
    }
}
