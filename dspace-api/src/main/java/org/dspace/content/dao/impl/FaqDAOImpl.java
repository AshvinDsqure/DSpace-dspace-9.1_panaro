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
import org.dspace.content.Faq;
import org.dspace.content.dao.FaqDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;

public class FaqDAOImpl extends AbstractHibernateDAO<Faq> implements FaqDAO {
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(FaqDAOImpl.class);

    protected FaqDAOImpl() {
        super();
    }

    @Override
    public Faq findByLegacyId(Context context, int legacyId, Class<Faq> clazz) throws SQLException {
        return null;
    }

    @Override
    public int countRows(Context context) throws SQLException {
        Query q = createQuery(context, "SELECT count(*) FROM Faq as f where f.isdelete=:isdelete");
        q.setParameter("isdelete", false);
        return count(q);
    }

    @Override
    public List<Faq> getAllFaqbyIsDeleteFalse(Context context) {
        try {
            Query query = createQuery(context, "SELECT f from  Faq as f where f.isdelete=:isdelete");
            query.setParameter("isdelete", false);
            return query.getResultList();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<Faq> searchAnswersByquestion(Context context, String searchstring) throws SQLException {
        try {
            Query query = createQuery(context, "SELECT f from  Faq as f where lower(f.question)  like :name");
            query.setParameter("name", "%" + searchstring.toLowerCase() + "%");
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("in error " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<Faq> getByStatus(Context context, String status,Integer offset,Integer limit) throws SQLException {
        try {
            Query query = createQuery(context, "SELECT f from  Faq as f where lower(f.status)=:status and f.isdelete=:isdelete order by f.index ASC");
            query.setParameter("status", status.toLowerCase());
            query.setParameter("isdelete", false);
            if (0 <= offset) {
                query.setFirstResult(offset);
            }
            if (0 <= limit) {
                query.setMaxResults(limit);
            }
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("in error " + e.getMessage());
            return null;
        }
    }

    @Override
    public int getCountByStatus(Context context, String status) throws SQLException {
        try {
            Query query = createQuery(context, "SELECT count(f) from  Faq as f where lower(f.status)=:status and f.isdelete=:isdelete");
            query.setParameter("status", status.toLowerCase());
            query.setParameter("isdelete", false);
            return count(query);
        }catch (Exception e){
            return 0;
        }
    }
}
