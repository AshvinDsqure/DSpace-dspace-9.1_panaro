/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.service;

import org.dspace.authorize.AuthorizeException;
import org.dspace.content.Faq;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;

/**
 * Service interface class for the WorkFlowProcessHistory object.
 * The implementation of this class is responsible for all business logic calls for the Item object and is autowired
 * by spring
 *
 * @author ashvinmajethiya
 */

public interface FaqService extends DSpaceObjectService<Faq>,DSpaceObjectLegacySupportService<Faq> {

    public List<Faq> findAll(Context context) throws SQLException;
    public Faq create(Context context, Faq Faq) throws SQLException, AuthorizeException;
    public int countRows(Context context) throws SQLException;
    List<Faq> searchAnswersByquestion(Context context, String searchstring) throws SQLException;
    List<Faq> getByStatus(Context context, String status,Integer offset,Integer limit) throws SQLException;
    int getCountByStatus(Context context, String status) throws SQLException;
    public List<Faq> getAllFaqbyIsDeleteFalse(Context context);
}
