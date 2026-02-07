/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

import org.apache.logging.log4j.Logger;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.dao.PageDetailDAO;
import org.dspace.content.service.PageDetailService;
import org.dspace.core.Constants;
import org.dspace.core.Context;
import org.dspace.event.Event;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PageDetailServiceImpl extends DSpaceObjectServiceImpl<PageDetail> implements PageDetailService {

    /**
     * log4j category
     */
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(Item.class);
    @Autowired(required = true)
    protected PageDetailDAO PageDetailDAO;
    protected PageDetailServiceImpl() {
        super();
    }
    @Override
    public PageDetail findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }
    @Override
    public PageDetail findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }
    @Override
    public void updateLastModified(Context context, PageDetail dso) throws SQLException, AuthorizeException {
        update(context, dso);
        //Also fire a modified event since the item HAS been modified
        context.addEvent(new Event(Event.MODIFY, Constants.ITEM, dso.getID(), null, getIdentifiers(context, dso)));
    }
    @Override
    public void delete(Context context, PageDetail dso) throws SQLException, AuthorizeException, IOException {
        PageDetailDAO.delete(context,dso);
    }
    @Override
    public int getSupportsTypeConstant() {
        return 0;
    }

    @Override
    public List<PageDetail> findAll(Context context) throws SQLException {
        return Optional.ofNullable(PageDetailDAO.findAll(context,PageDetail.class)).orElse(new ArrayList<>());

    }
    @Override
    public PageDetail create(Context context, PageDetail PageDetail) throws SQLException, AuthorizeException {
        PageDetail= PageDetailDAO.create(context,PageDetail);
        return PageDetail;
    }
    @Override
    public List<PageDetail> findAll(Context context, Integer limit, Integer offset) throws SQLException {
        return  Optional.ofNullable(PageDetailDAO.findAll(context,PageDetail.class,limit,
                offset)).orElse(new ArrayList<>());
    }
    @Override
    public int countRows(Context context) throws SQLException {
        return PageDetailDAO.countRows(context);
    }

    @Override
    public PageDetail findByName(Context context, String name)  throws SQLException {
        return PageDetailDAO.findByName(context,name);
    }

    @Override
    public List<PageDetail> findByMasterName(Context context, String mastername, Integer offset, Integer limit) throws SQLException {
        return PageDetailDAO.findByMasterName(context,mastername,offset,limit);
    }

    @Override
    public int countfindByMasterName(Context context, String mastername) throws SQLException {
        return PageDetailDAO.countfindByMasterName(context,mastername);
    }

    @Override
    public PageDetail find(Context context, UUID uuid) throws SQLException {
        return PageDetailDAO.findByID(context,PageDetail.class,uuid);
    }
    @Override
    public void update(Context context, PageDetail PageDetail) throws SQLException, AuthorizeException {
        this.PageDetailDAO.save(context, PageDetail);
    }
}