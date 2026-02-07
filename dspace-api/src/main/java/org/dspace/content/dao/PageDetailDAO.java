/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao;
import org.dspace.content.PageDetail;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;

public interface PageDetailDAO extends DSpaceObjectLegacySupportDAO<PageDetail>{
    int countRows(Context context) throws SQLException;
    PageDetail findByName(Context context, String name) throws SQLException;

    public List<PageDetail> findByMasterName(Context context, String mastername, Integer offset, Integer limit) throws SQLException;
    public int countfindByMasterName(Context context, String mastername) throws SQLException;

}