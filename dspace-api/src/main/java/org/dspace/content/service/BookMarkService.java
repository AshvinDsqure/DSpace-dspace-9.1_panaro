/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.service;

import org.dspace.authorize.AuthorizeException;
import org.dspace.content.BookMark;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * Service interface class for the WorkFlowProcessHistory object.
 * The implementation of this class is responsible for all business logic calls for the Item object and is autowired
 * by spring
 *
 * @author ashvinmajethiya
 */

public interface BookMarkService extends DSpaceObjectService<BookMark>,DSpaceObjectLegacySupportService<BookMark> {
    public List<BookMark> findAll(Context context) throws SQLException;
    public BookMark create(Context context, BookMark BookMark) throws SQLException, AuthorizeException;
    public List<BookMark> findAll(Context context, Integer limit, Integer offset) throws SQLException;
    public int countRows(Context context) throws SQLException;
    List<BookMark> getBookMark(Context context, UUID epersonid,Integer offset, Integer limit)  throws SQLException;
    public int countBookMark(Context context,UUID epersonid) throws SQLException;

    BookMark getBookMark(Context context,UUID itemid,UUID userid)  throws SQLException;
}
