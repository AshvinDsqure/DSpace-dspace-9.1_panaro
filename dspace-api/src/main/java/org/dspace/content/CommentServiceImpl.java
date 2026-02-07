/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */

package org.dspace.content;

import org.apache.logging.log4j.Logger;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.dao.CommentDAO;
import org.dspace.content.service.CommentService;
import org.dspace.core.Constants;
import org.dspace.core.Context;
import org.dspace.event.Event;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

public class CommentServiceImpl extends DSpaceObjectServiceImpl<Comment> implements CommentService {
    /**
     * log4j category
     */
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(CommentServiceImpl.class);
    @Autowired(required = true)
    protected CommentDAO CommentDAO;
    protected CommentServiceImpl() {
        super();
    }
    @Override
    public Comment findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }
    @Override
    public Comment findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }
    @Override
    public void updateLastModified(Context context, Comment dso) throws SQLException, AuthorizeException {
        update(context, dso);
        //Also fire a modified event since the item HAS been modified
        context.addEvent(new Event(Event.MODIFY, Constants.ITEM, dso.getID(), null, getIdentifiers(context, dso)));
    }
    @Override
    public void delete(Context context, Comment dso) throws SQLException, AuthorizeException, IOException {
        CommentDAO.delete(context,dso);
    }
    @Override
    public int getSupportsTypeConstant() {
        return 0;
    }
    @Override
    public List<Comment> findAll(Context context) throws SQLException {
        return Optional.ofNullable(CommentDAO.findAll(context,Comment.class)).orElse(new ArrayList<>());
    }
    @Override
    public Comment create(Context context, Comment Comment) throws SQLException, AuthorizeException {
        Comment= CommentDAO.create(context,Comment);
        return Comment;
    }
    @Override
    public List<Comment> findAll(Context context, Integer limit, Integer offset) throws SQLException {
        return  Optional.ofNullable(CommentDAO.findAll(context,Comment.class,limit,
                offset)).orElse(new ArrayList<>());
    }
    @Override
    public int countRows(Context context) throws SQLException {
        return CommentDAO.countRows(context);
    }

    @Override
    public List<Comment> getComments(Context context, UUID itemid,Integer status,Integer offset, Integer limit) throws SQLException {
        return CommentDAO.getComments(context,itemid,status,offset,limit);
    }

    @Override
    public int countComment(Context context, UUID itemid,Integer status) throws SQLException {
        return CommentDAO.countComment(context,itemid,status);
    }

    @Override
    public int ratingCount(Context context, UUID itemid) throws SQLException {
        return CommentDAO.ratingCount(context,itemid);
    }

    @Override
    public int countCommentByType(Context context, Integer status) throws SQLException {
        return CommentDAO.countCommentByType(context,status);
    }

    @Override
    public List<Comment> getCommentbyType(Context context, Integer status,Integer offset, Integer limit) throws SQLException {
        return CommentDAO.getCommentbyType(context, status,offset,limit);
    }

    @Override
    public Map<Integer, Integer> getAllRatingByaggregationByItemID(Context context, Item item) throws SQLException {
        return CommentDAO.getAllRatingByaggregationByItemID(context, item);
    }

    @Override
    public Double findRaitingAvg(Context context, UUID itemid) throws SQLException {
        return CommentDAO.findRaitingAvg(context,itemid);
    }

    @Override
    public Comment findYourRaiting(Context context, UUID itemid, UUID userid) throws SQLException {
        return CommentDAO.findYourRaiting(context,itemid,userid);
    }


    @Override
    public Comment find(Context context, UUID uuid) throws SQLException {
        return CommentDAO.findByID(context,Comment.class,uuid);
    }
    public void update(Context context, Comment Comment) throws SQLException, AuthorizeException {

        this.CommentDAO.save(context, Comment);
    }
}