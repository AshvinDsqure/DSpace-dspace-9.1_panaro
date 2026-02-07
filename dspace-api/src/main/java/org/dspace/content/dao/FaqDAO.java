/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao;

import org.dspace.content.Faq;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;

public interface FaqDAO extends DSpaceObjectLegacySupportDAO<Faq>{
    public int countRows(Context context) throws SQLException;
    public List<Faq> getAllFaqbyIsDeleteFalse(Context context);
    List<Faq> searchAnswersByquestion(Context context, String searchstring) throws SQLException;
    List<Faq> getByStatus(Context context, String status,Integer offser,Integer limit) throws SQLException;
    int getCountByStatus(Context context, String status) throws SQLException;
}
