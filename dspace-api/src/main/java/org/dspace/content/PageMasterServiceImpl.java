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
import org.dspace.content.dao.PageMasterDAO;
import org.dspace.content.service.PageMasterService;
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

public class PageMasterServiceImpl extends DSpaceObjectServiceImpl<PageMaster> implements PageMasterService {

    /**
     * log4j category
     */
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(Item.class);
    @Autowired(required = true)
    protected PageMasterDAO PageMasterDAO;
    protected PageMasterServiceImpl() {
        super();
    }
    @Override
    public PageMaster findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }
    @Override
    public PageMaster findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }
    @Override
    public void updateLastModified(Context context, PageMaster dso) throws SQLException, AuthorizeException {
        update(context, dso);
        //Also fire a modified event since the item HAS been modified
        context.addEvent(new Event(Event.MODIFY, Constants.ITEM, dso.getID(), null, getIdentifiers(context, dso)));
    }
    @Override
    public void delete(Context context, PageMaster dso) throws SQLException, AuthorizeException, IOException {
        PageMasterDAO.delete(context,dso);
    }
    @Override
    public int getSupportsTypeConstant() {
        return 0;
    }

    @Override
    public List<PageMaster> findAll(Context context) throws SQLException {
        return Optional.ofNullable(PageMasterDAO.findAll(context,PageMaster.class)).orElse(new ArrayList<>());

    }
    @Override
    public PageMaster create(Context context, PageMaster PageMaster) throws SQLException, AuthorizeException {
        PageMaster= PageMasterDAO.create(context,PageMaster);
        return PageMaster;
    }
    @Override
    public List<PageMaster> findAll(Context context, Integer limit, Integer offset) throws SQLException {
        return  Optional.ofNullable(PageMasterDAO.findAll(context,PageMaster.class,limit,
                offset)).orElse(new ArrayList<>());
    }
    @Override
    public int countRows(Context context) throws SQLException {
        return PageMasterDAO.countRows(context);
    }

    @Override
    public PageMaster findByName(Context context, String name)  throws SQLException {
        return PageMasterDAO.findByName(context,name);
    }

    @Override
    public PageMaster find(Context context, UUID uuid) throws SQLException {
        return PageMasterDAO.findByID(context,PageMaster.class,uuid);
    }
    @Override
    public void update(Context context, PageMaster PageMaster) throws SQLException, AuthorizeException {
        this.PageMasterDAO.save(context, PageMaster);
    }
}