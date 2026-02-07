/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao.impl;

import jakarta.persistence.Query;
import org.apache.logging.log4j.Logger;
import org.dspace.content.BookMark;
import org.dspace.content.dao.BookMarkDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class BookMarkDAOImpl extends AbstractHibernateDAO<BookMark> implements BookMarkDAO {
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(BookMarkDAOImpl.class);
    protected BookMarkDAOImpl() {
        super();
    }
    @Override
    public BookMark findByLegacyId(Context context, int legacyId, Class<BookMark> clazz) throws SQLException {
        return null;
    }
    @Override
    public int countRows(Context context) throws SQLException {
        return count(createQuery(context, "SELECT count(*) FROM BookMark"));
    }
    @Override
    public List<BookMark> getBookMarks(Context context,UUID epersonid,Integer offset, Integer limit) throws SQLException {
        Query query = createQuery(context, "SELECT c FROM BookMark as c join c.submitter as ep where ep.id=:epersonid and c.status=:status");
        query.setParameter("epersonid",epersonid);
        query.setParameter("status","active");

        if (0 <= offset) {
            query.setFirstResult(offset);
        }
        if (0 <= limit) {
            query.setMaxResults(limit);
        }
        return query.getResultList();
    }

    @Override
    public BookMark getBookMark(Context context, UUID itemid, UUID userid) throws SQLException {
        Query query = createQuery(context, "SELECT c FROM BookMark as c join c.submitter as ep left join c.item as i where ep.id=:epersonid and i.id=:itemid");
        query.setParameter("epersonid",userid);
        query.setParameter("itemid",itemid);
        query.setFirstResult(0);
        query.setMaxResults(1);
        return (BookMark) query.getSingleResult();
    }

    @Override
    public int countBookMark(Context context, UUID eporsonid) throws SQLException {
        Query query = createQuery(context, "SELECT count(c) FROM BookMark as c join c.submitter as ep where ep.id=:epersonid and c.status=:status");
        query.setParameter("epersonid",eporsonid);
        query.setParameter("status","active");
        return count(query);
    }
}
