/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model;

import java.util.Date;
import java.util.Map;

public class CommentRest extends  DSpaceObjectRest{
    public static final String NAME = "comment";
    public static final String PLURAL_NAME = "comments";
    public static final String CATEGORY = RestAddressableModel.COMMENT;
    public static final String GROUPS = "groups";
    private Integer legacyId;
    private String comment;
    private EPersonRest submitterRest = null;
    private EPersonRest flagbyRest = null;
    private ItemRest itemRest = null;
    private Float ratingcount;
    private Integer status;
    private Date actiondate;
    private Map<Integer,Integer>raitingmap;
    private Integer commenttype ; //1 comment  2 for ratting
    public Integer getLegacyId() {
        return legacyId;
    }
    public void setLegacyId(Integer legacyId) {
        this.legacyId = legacyId;
    }
    @Override
    public String getCategory() {
        return CATEGORY;
    }
    @Override
    public String getType() {
        return NAME;
    }




    @Override
    public String getTypePlural() {
        return PLURAL_NAME;
    }

    public EPersonRest getSubmitterRest() {
        return submitterRest;
    }

    public void setSubmitterRest(EPersonRest submitterRest) {
        this.submitterRest = submitterRest;
    }

    public ItemRest getItemRest() {
        return itemRest;
    }

    public void setItemRest(ItemRest itemRest) {
        this.itemRest = itemRest;
    }

    public Float getRatingcount() {
        return ratingcount;
    }

    public void setRatingcount(Float ratingcount) {
        this.ratingcount = ratingcount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getCommenttype() {
        return commenttype;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getActiondate() {
        return actiondate;
    }

    public void setActiondate(Date actiondate) {
        this.actiondate = actiondate;
    }

    public Map<Integer, Integer> getRaitingmap() {
        return raitingmap;
    }

    public void setRaitingmap(Map<Integer, Integer> raitingmap) {
        this.raitingmap = raitingmap;
    }

    public void setCommenttype(Integer commenttype) {
        this.commenttype = commenttype;
    }

    public EPersonRest getFlagbyRest() {
        return flagbyRest;
    }

    public void setFlagbyRest(EPersonRest flagbyRest) {
        this.flagbyRest = flagbyRest;
    }


}
