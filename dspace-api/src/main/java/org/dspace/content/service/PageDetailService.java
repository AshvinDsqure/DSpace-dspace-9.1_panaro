/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.service;

import org.dspace.authorize.AuthorizeException;
import org.dspace.content.PageDetail;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;
/**
 * Service interface class for the LatterCategory object.
 * The implementation of this class is responsible for all business logic calls for the Item object and is autowired
 * by spring
 *
 * @author ashvinmajethiya
 */


public interface PageDetailService extends DSpaceObjectService<PageDetail>,DSpaceObjectLegacySupportService<PageDetail> {
    public List<PageDetail> findAll(Context context) throws SQLException;

    public PageDetail create(Context context, PageDetail PageDetail) throws SQLException, AuthorizeException;
    /**
     * Get All WorkflowProcess based on limit and offset
     * set are included. The order of the list is indeterminate.
     *
     * @param context DSpace context object
     * @param limit   limit
     * @param offset  offset
     * @return an iterator over the items in the archive.
     * @throws SQLException if database error
     */
    public List<PageDetail> findAll(Context context, Integer limit, Integer offset) throws SQLException;
    public int countRows(Context context) throws SQLException;
    PageDetail findByName(Context context, String name) throws  SQLException;
    public List<PageDetail> findByMasterName(Context context, String mastername, Integer offset, Integer limit) throws SQLException;
    public int countfindByMasterName(Context context, String mastername) throws SQLException;

}
