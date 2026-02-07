/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.service;

import org.dspace.authorize.AuthorizeException;
import org.dspace.content.Comment;
import org.dspace.content.Item;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service interface class for the WorkFlowProcessHistory object.
 * The implementation of this class is responsible for all business logic calls for the Item object and is autowired
 * by spring
 *
 * @author ashvinmajethiya
 */

public interface CommentService extends DSpaceObjectService<Comment>,DSpaceObjectLegacySupportService<Comment> {
    public List<Comment> findAll(Context context) throws SQLException;
    public Comment create(Context context, Comment Comment) throws SQLException, AuthorizeException;
    public List<Comment> findAll(Context context, Integer limit, Integer offset) throws SQLException;
    public int countRows(Context context) throws SQLException;
    List<Comment> getComments(Context context, UUID itemid,Integer status,Integer offset, Integer limit)  throws SQLException;
    public int countComment(Context context,UUID itemid,Integer status) throws SQLException;
    public int ratingCount(Context context, UUID itemid) throws SQLException;
    public int countCommentByType(Context context,Integer status) throws SQLException;
    List<Comment> getCommentbyType(Context context,Integer status,Integer offset, Integer limit)  throws SQLException;
    public Map<Integer,Integer> getAllRatingByaggregationByItemID(Context context, Item Itme) throws SQLException;
    public Double findRaitingAvg(Context context, UUID itemid) throws SQLException;
    public Comment findYourRaiting(Context context, UUID itemid,UUID userid) throws SQLException;

}
