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
import org.dspace.content.dao.BookMarkDAO;
import org.dspace.content.service.BookMarkService;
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

public class BookMarkServiceImpl extends DSpaceObjectServiceImpl<BookMark> implements BookMarkService {
    /**
     * log4j category
     */
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(BookMarkServiceImpl.class);
    @Autowired(required = true)
    protected BookMarkDAO BookMarkDAO;
    protected BookMarkServiceImpl() {
        super();
    }
    @Override
    public BookMark findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }
    @Override
    public BookMark findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }
    @Override
    public void updateLastModified(Context context, BookMark dso) throws SQLException, AuthorizeException {
        update(context, dso);
        //Also fire a modified event since the item HAS been modified
        context.addEvent(new Event(Event.MODIFY, Constants.ITEM, dso.getID(), null, getIdentifiers(context, dso)));
    }
    @Override
    public void delete(Context context, BookMark dso) throws SQLException, AuthorizeException, IOException {
        BookMarkDAO.delete(context,dso);
    }
    @Override
    public int getSupportsTypeConstant() {
        return 0;
    }
    @Override
    public List<BookMark> findAll(Context context) throws SQLException {
        return Optional.ofNullable(BookMarkDAO.findAll(context,BookMark.class)).orElse(new ArrayList<>());
    }
    @Override
    public BookMark create(Context context, BookMark BookMark) throws SQLException, AuthorizeException {
        BookMark= BookMarkDAO.create(context,BookMark);
        return BookMark;
    }
    @Override
    public List<BookMark> findAll(Context context, Integer limit, Integer offset) throws SQLException {
        return  Optional.ofNullable(BookMarkDAO.findAll(context,BookMark.class,limit,
                offset)).orElse(new ArrayList<>());
    }
    @Override
    public int countRows(Context context) throws SQLException {
        return BookMarkDAO.countRows(context);
    }
    @Override
    public List<BookMark> getBookMark(Context context, UUID epersonid,Integer offset, Integer limit) throws SQLException {
        return BookMarkDAO.getBookMarks(context,epersonid,offset,limit);
    }
    @Override
    public int countBookMark(Context context, UUID epersonid) throws SQLException {
        return BookMarkDAO.countBookMark(context,epersonid);
    }

    @Override
    public BookMark getBookMark(Context context, UUID itemid, UUID userid) throws SQLException {
        return BookMarkDAO.getBookMark(context,itemid,userid);
    }

    @Override
    public BookMark find(Context context, UUID uuid) throws SQLException {
        return BookMarkDAO.findByID(context,BookMark.class,uuid);
    }
    public void update(Context context, BookMark BookMark) throws SQLException, AuthorizeException {
        this.BookMarkDAO.save(context, BookMark);
    }
}