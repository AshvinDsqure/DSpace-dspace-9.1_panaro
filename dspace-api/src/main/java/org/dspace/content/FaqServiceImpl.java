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
import org.dspace.content.dao.FaqDAO;
import org.dspace.content.service.FaqService;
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

public class FaqServiceImpl extends DSpaceObjectServiceImpl<Faq> implements FaqService {
    /**
     * log4j category
     */
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(FaqServiceImpl.class);
    @Autowired(required = true)
    protected FaqDAO FaqDAO;
    protected FaqServiceImpl() {
        super();
    }
    @Override
    public Faq findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }
    @Override
    public Faq findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }
    @Override
    public void updateLastModified(Context context, Faq dso) throws SQLException, AuthorizeException {
        update(context, dso);
        //Also fire a modified event since the item HAS been modified
        context.addEvent(new Event(Event.MODIFY, Constants.ITEM, dso.getID(), null, getIdentifiers(context, dso)));
    }
    @Override
    public void delete(Context context, Faq dso) throws SQLException, AuthorizeException, IOException {
        FaqDAO.delete(context,dso);
    }
    @Override
    public int getSupportsTypeConstant() {
        return 0;
    }
    @Override
    public List<Faq> findAll(Context context) throws SQLException {
        return Optional.ofNullable(FaqDAO.findAll(context,Faq.class)).orElse(new ArrayList<>());
    }
    @Override
    public Faq create(Context context, Faq Faq) throws SQLException, AuthorizeException {
        Faq= FaqDAO.create(context,Faq);
        return Faq;
    }
    @Override
    public int countRows(Context context) throws SQLException {
        return FaqDAO.countRows(context);
    }

    @Override
    public List<Faq> searchAnswersByquestion(Context context, String searchstring) throws SQLException {
        return FaqDAO.searchAnswersByquestion(context,searchstring);
    }

    @Override
    public List<Faq> getByStatus(Context context, String status,Integer offset,Integer limit) throws SQLException {
        return FaqDAO.getByStatus(context,status,offset,limit);
    }

    @Override
    public int getCountByStatus(Context context, String status) throws SQLException {
        return FaqDAO.getCountByStatus(context,status);
    }

    @Override
    public List<Faq> getAllFaqbyIsDeleteFalse(Context context) {
        return FaqDAO.getAllFaqbyIsDeleteFalse(context);
    }

    @Override
    public Faq find(Context context, UUID uuid) throws SQLException {
        return FaqDAO.findByID(context,Faq.class,uuid);
    }
    public void update(Context context, Faq Faq) throws SQLException, AuthorizeException {
        this.FaqDAO.save(context, Faq);
    }
}