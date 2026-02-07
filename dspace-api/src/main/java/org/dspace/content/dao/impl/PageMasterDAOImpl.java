/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao.impl;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.apache.logging.log4j.Logger;
import org.dspace.content.PageMaster;
import org.dspace.content.dao.PageMasterDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;

import java.sql.SQLException;

public class PageMasterDAOImpl extends AbstractHibernateDAO<PageMaster> implements PageMasterDAO {
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(PageMasterDAOImpl.class);

    protected PageMasterDAOImpl() {
        super();
    }

    @Override
    public PageMaster findByLegacyId(Context context, int legacyId, Class<PageMaster> clazz) throws SQLException {
        return null;
    }

    @Override
    public int countRows(Context context) throws SQLException {
        return count(createQuery(context, "SELECT count(*) FROM PageMaster"));
    }
    @Override
    public PageMaster findByName(Context context, String name) throws SQLException {
        CriteriaBuilder criteriaBuilder = getCriteriaBuilder(context);
        CriteriaQuery<PageMaster> criteriaQuery = getCriteriaQuery(criteriaBuilder, PageMaster.class);
        Root<PageMaster> PageMasterRoot= criteriaQuery.from(PageMaster.class);
        criteriaQuery.select(PageMasterRoot)
                .where(criteriaBuilder.equal(PageMasterRoot.get("mastername"),name));
        return singleResult(context,criteriaQuery);
    }
}