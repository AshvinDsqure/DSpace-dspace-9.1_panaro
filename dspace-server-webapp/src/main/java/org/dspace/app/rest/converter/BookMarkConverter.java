/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import org.dspace.app.rest.model.BookMarkRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.content.BookMark;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BookMarkConverter extends DSpaceObjectConverter<BookMark, BookMarkRest> {

    @Autowired
    EPersonConverter ePersonConverter;
    @Autowired
    ItemConverter itemConverter;

    @Override
    public Class<BookMark> getModelClass() {
        return BookMark.class;
    }

    @Override
    protected BookMarkRest newInstance() {
        return new BookMarkRest();
    }


    public BookMarkRest convert(BookMark obj, Projection projection) {
        BookMarkRest rest = new BookMarkRest();
        if (obj.getSubmitter() != null) {
            rest.setSubmitterRest(ePersonConverter.convertbyBook(obj.getSubmitter(), projection));
        }
        if (obj.getBookmarkname() != null) {
            rest.setBookmarkname(obj.getBookmarkname());
        }
        if (obj.getItem() != null) {
            rest.setItemRest(itemConverter.convert(obj.getItem(), projection));
        }
        if (obj.getStatus() != null) {
            rest.setStatus(obj.getStatus());
        }
        rest.setUuid(obj.getID().toString());
        return rest;
    }
    public BookMarkRest isconvert(BookMark obj, Projection projection) {
        BookMarkRest rest = new BookMarkRest();
        if (obj.getStatus() != null) {
            rest.setStatus(obj.getStatus());
        }
        rest.setUuid(obj.getID().toString());
        return rest;
    }
    public BookMark convert(Context context, BookMarkRest rest) throws Exception {
        BookMark obj = new BookMark();
        if (rest.getBookmarkname() != null) {
            obj.setBookmarkname(rest.getBookmarkname());
        }
        if (rest.getSubmitterRest() != null) {
            obj.setSubmitter(context.getCurrentUser());
        }
        if (rest.getItemRest() != null) {
            obj.setItem(itemConverter.convert(rest.getItemRest(), context));
        }
        if (rest.getStatus() != null) {
            obj.setStatus(rest.getStatus());
        }
        return obj;
    }
    public BookMark convert(Context context,  BookMark obj,BookMarkRest rest) throws Exception {
        if (rest.getBookmarkname() != null) {
            obj.setBookmarkname(rest.getBookmarkname());
        }
        if (rest.getSubmitterRest() != null) {
            obj.setSubmitter(context.getCurrentUser());
        }
        if (rest.getItemRest() != null) {
            obj.setItem(itemConverter.convert(rest.getItemRest(), context));
        }
        if (rest.getStatus() != null) {
            //System.out.println("status::"+rest.getStatus());
            obj.setStatus(rest.getStatus());
        }
        return obj;
    }
}
