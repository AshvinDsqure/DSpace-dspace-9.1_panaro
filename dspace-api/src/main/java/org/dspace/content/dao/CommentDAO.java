/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */

package org.dspace.content.dao;

import org.dspace.content.Comment;
import org.dspace.content.Item;
import org.dspace.core.Context;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CommentDAO extends DSpaceObjectLegacySupportDAO<Comment>{
    int countRows(Context context) throws SQLException;
    public List<Comment> getComments(Context context,UUID itemid,Integer status,Integer offset, Integer limit) throws SQLException;
    public List<Comment> getCommentbyType(Context context, Integer status,Integer offset, Integer limit) throws SQLException;;
    public int countComment(Context context, UUID itemid,Integer status) throws SQLException;
    public int ratingCount(Context context, UUID itemid) throws SQLException;
    public Double findRaitingAvg(Context context, UUID itemid) throws SQLException;
    public Comment findYourRaiting(Context context, UUID itemid,UUID userid) throws SQLException;

    public int countCommentByType(Context context, Integer status) throws SQLException;
    public Map<Integer,Integer> getAllRatingByaggregationByItemID(Context context, Item item) throws SQLException;

}
