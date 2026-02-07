/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao.impl;

import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.apache.logging.log4j.Logger;
import org.dspace.content.PageDetail;
import org.dspace.content.dao.PageDetailDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;


import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class PageDetailDAOImpl extends AbstractHibernateDAO<PageDetail> implements PageDetailDAO {
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(PageDetailDAOImpl.class);

    protected PageDetailDAOImpl() {
        super();
    }

    @Override
    public PageDetail findByLegacyId(Context context, int legacyId, Class<PageDetail> clazz) throws SQLException {
        return null;
    }

    @Override
    public int countRows(Context context) throws SQLException {
        return count(createQuery(context, "SELECT count(*) FROM PageDetail"));
    }
    @Override
    public PageDetail findByName(Context context, String name) throws SQLException {
        CriteriaBuilder criteriaBuilder = getCriteriaBuilder(context);
        CriteriaQuery<PageDetail> criteriaQuery = getCriteriaQuery(criteriaBuilder, PageDetail.class);
        Root<PageDetail> PageDetailRoot= criteriaQuery.from(PageDetail.class);
        criteriaQuery.select(PageDetailRoot)
                .where(criteriaBuilder.equal(PageDetailRoot.get("mastername"),name));
        return singleResult(context,criteriaQuery);
    }

    @Override
    public List<PageDetail> findByMasterName(Context context, String mastername, Integer offset, Integer limit) throws SQLException {
        try {
            Query query = createQuery(context, "SELECT mv from  PageDetail as mv join mv.pagemaster as m where m.id=:master and mv.isdelete=:isdelete ORDER BY mv.index ASC");
            query.setParameter("master", UUID.fromString(mastername));
            query.setParameter("isdelete",false);
            return query.getResultList();
        }catch (Exception e){
            System.out.println("in error " + e.getMessage());
            return null;
        }
    }

    @Override
    public int countfindByMasterName(Context context, String mastername) throws SQLException {
        try {
            Query query = createQuery(context, "SELECT count(mv) from  PageDetail as mv join mv.pagemaster as m where m.id=:master and mv.isdelete=:isdelete");
            query.setParameter("master", UUID.fromString(mastername));
            query.setParameter("isdelete",false);
            return count(query);
        }catch (Exception e){
            System.out.println("in error " + e.getMessage());
            return 0;
        }
    }
}