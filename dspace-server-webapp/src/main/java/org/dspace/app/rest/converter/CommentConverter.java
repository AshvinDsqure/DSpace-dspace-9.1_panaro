/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import org.dspace.app.rest.model.CommentRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.content.Comment;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CommentConverter extends DSpaceObjectConverter<Comment, CommentRest> {

    @Autowired
    EPersonConverter ePersonConverter;
    @Autowired
    ItemConverter itemConverter;

    @Override
    public Class<Comment> getModelClass() {
        return Comment.class;
    }

    @Override
    protected CommentRest newInstance() {
        return new CommentRest();
    }


    public CommentRest convert(Comment obj, Projection projection) {
        CommentRest rest = new CommentRest();
        if (obj.getSubmitter() != null) {
            rest.setSubmitterRest(ePersonConverter.convert(obj.getSubmitter(), projection));
        }
        if (obj.getFlagby() != null) {
            rest.setFlagbyRest(ePersonConverter.convert(obj.getFlagby(), projection));
        }
        if (obj.getComment() != null) {
            rest.setComment(obj.getComment());
        }
        if (obj.getRatingcount() != null) {
            rest.setRatingcount(obj.getRatingcount());
        }
        rest.setStatus(obj.getStatus());
        rest.setCommenttype(obj.getCommenttype());
        if (obj.getItem() != null) {
            rest.setItemRest(itemConverter.convertrbybook(obj.getItem(), projection));
        }
        if (obj.getActionDate() != null) {
            rest.setActiondate(obj.getActionDate());
        }
        rest.setUuid(obj.getID().toString());
        return rest;
    }

    public Comment convert(Context context, CommentRest rest) throws Exception {
        Comment obj = new Comment();
        if (rest.getComment() != null) {
            obj.setComment(rest.getComment());
        }
        if (rest.getSubmitterRest() != null) {
            obj.setSubmitter(context.getCurrentUser());
        }
        if (rest.getCommenttype() != null) {
            obj.setCommenttype(rest.getCommenttype());
        }
        if (rest.getItemRest() != null) {
            //System.out.println("rest.getItemRest():::set:"+rest.getItemRest().getId());
            obj.setItem(itemConverter.convert(rest.getItemRest(), context));
        }
        if (rest.getRatingcount() != null) {
          obj.setRatingcount(rest.getRatingcount());
        }
        return obj;
    }
    public Comment convertforupdate(Context context,Comment obj,CommentRest rest) throws Exception {
        if (rest.getComment() != null) {
            obj.setComment(rest.getComment());
        }
        if (rest.getSubmitterRest() != null) {
            obj.setSubmitter(context.getCurrentUser());
        }
        if (rest.getCommenttype() != null) {
            obj.setCommenttype(rest.getCommenttype());
        }
        if (rest.getItemRest() != null) {
            obj.setItem(itemConverter.convert(rest.getItemRest(), context));
        }
        if (rest.getRatingcount() != null) {
            obj.setRatingcount(rest.getRatingcount());
        }
        if(rest.getStatus()!=null) {
            obj.setStatus(rest.getStatus());
        }
        return obj;
    }
}