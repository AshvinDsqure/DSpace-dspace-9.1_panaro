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
import org.dspace.content.Comment;
import org.dspace.content.Item;
import org.dspace.content.dao.CommentDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;
import org.dspace.dmsenum.CommentType;

import javax.persistence.NoResultException;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CommentDAOImpl extends AbstractHibernateDAO<Comment> implements CommentDAO {
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(CommentDAOImpl.class);

    protected CommentDAOImpl() {
        super();
    }

    @Override
    public Comment findByLegacyId(Context context, int legacyId, Class<Comment> clazz) throws SQLException {
        return null;
    }

    @Override
    public int countRows(Context context) throws SQLException {
        Query query = createQuery(context, "SELECT count(*) FROM Comment where commenttype =:commenttype ");
        query.setParameter("commenttype", CommentType.COMMENT.getId());
        return count(query);
    }

    @Override
    public List<Comment> getComments(Context context, UUID itemid, Integer status, Integer offset, Integer limit) throws SQLException {
        Query query = createQuery(context, "SELECT c FROM Comment as c join c.item as i where c.status=:status and i.id=:itemid and  commenttype =:commenttype");
        query.setParameter("itemid", itemid);
        query.setParameter("status", status);
        query.setParameter("commenttype", CommentType.COMMENT.getId());
        if (0 <= offset) {
            query.setFirstResult(offset);
        }
        if (0 <= limit) {
            query.setMaxResults(limit);
        }
        return query.getResultList();
    }

    @Override
    public List<Comment> getCommentbyType(Context context, Integer status, Integer offset, Integer limit) throws SQLException {
        Query query = createQuery(context, "SELECT c FROM Comment as c  where c.status=:status and c.commenttype =:commenttype");
        query.setParameter("status", status);
        query.setParameter("commenttype", CommentType.COMMENT.getId());
        if (0 <= offset) {
            query.setFirstResult(offset);
        }
        if (0 <= limit) {
            query.setMaxResults(limit);
        }
        return query.getResultList();
    }

    @Override
    public int countComment(Context context, UUID itemid, Integer status) throws SQLException {
        Query query = createQuery(context, "SELECT count(c)  FROM Comment as c left join c.item as i where c.status=:status and i.id=:itemid and commenttype =:commenttype");
        query.setParameter("itemid", itemid);
        query.setParameter("status", status);
        query.setParameter("commenttype", CommentType.COMMENT.getId());
        return count(query);
    }

    @Override
    public int ratingCount(Context context, UUID itemid) throws SQLException {
        Query query = createQuery(context, "SELECT count(c)  FROM Comment as c left join c.item as i where  i.id=:itemid and commenttype =:commenttype");
        query.setParameter("itemid", itemid);
        query.setParameter("commenttype", CommentType.RATING.getId());
        return count(query);
    }


    @Override
    public int countCommentByType(Context context, Integer status) throws SQLException {
        Query query = createQuery(context, "SELECT count(c) FROM Comment as c left join c.item as i  left join i.submitter as e where c.status=:status and c.commenttype =:commenttype");
        query.setParameter("status", status);
        query.setParameter("commenttype", CommentType.COMMENT.getId());
        return count(query);
    }

    @Override
    public Double findRaitingAvg(Context context, UUID itemid) throws SQLException {
        try {
            Query query = createQuery(context, "SELECT avg(c.ratingcount)  FROM Comment as c left join c.item as i where  i.id=:itemid and commenttype =:commenttype and c.status=:status");
            query.setParameter("itemid", itemid);
            query.setParameter("status", CommentType.COMMENT.getId());
            query.setParameter("commenttype", CommentType.RATING.getId());
            Double d = (Double) query.getSingleResult();
            if (d != null) {
                return d;
            } else {
                return 0.0;
            }
        } catch (Exception e) {
            return 0.0;
        }
    }

    @Override
    public Comment findYourRaiting(Context context, UUID itemid, UUID userid) throws SQLException {
        try {
            Query query = createQuery(context, "SELECT c FROM Comment as c left join c.submitter as e left join c.item as i where e.id=:userid and i.id=:itemid and commenttype =:commenttype and c.status=:status");
            query.setParameter("itemid", itemid);
            query.setParameter("userid", userid);
            query.setParameter("status", CommentType.COMMENT.getId());//1
            query.setParameter("commenttype", CommentType.RATING.getId());//2
            query.setFirstResult(0);
            query.setMaxResults(1);
            return (Comment) query.getSingleResult();
        } catch (NoResultException e) {
            System.out.println("error" + e.getMessage());
            return null;
        } catch (SQLException e) {
            System.out.println("error" + e.getMessage());
            return null;
        }
    }

    @Override
    public Map<Integer, Integer> getAllRatingByaggregationByItemID(Context context, Item item) throws SQLException {
        Query query = createQuery(context, "SELECT c.ratingcount,count(c.ratingcount) FROM Comment as c join c.item as i where  i.id=:itemid1 and c.commenttype =:commenttype1 and c.status=:status1 group by c.ratingcount");
        query.setParameter("itemid1", item.getID());
        query.setParameter("status1", CommentType.COMMENT.getId());
        query.setParameter("commenttype1", CommentType.RATING.getId());
        List<Object[]> results = query.getResultList();
        Map<Integer, Integer> avrageRatting = new HashMap<>();
        for (Object[] result : results) {
            Float rating = (Float) result[0];
            Long count = (Long) result[1];
           // System.out.println("rating :" + rating + " count :" + count);
            avrageRatting.put(rating.intValue(), count.intValue());
        }
        return avrageRatting;
    }
}
