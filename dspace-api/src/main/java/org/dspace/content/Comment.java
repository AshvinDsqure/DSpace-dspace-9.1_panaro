/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

import org.dspace.eperson.EPerson;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Temporal;

import java.util.Date;

/**
 * Class representing a community
 * <P>
 * The community's metadata (name, introductory text etc.) is loaded into'
 * memory. Changes to this metadata are only reflected in the database after
 * <code>update</code> is called.
 *
 * @author Ashvin Majethiya
 */
@Entity
@Table(name = "comment")
public class Comment extends DSpaceObject implements DSpaceObjectLegacySupport {
    /**
     * Wild card for Dublin Core metadata qualifiers/languages
     */
    public static final String ANY = "*";
    @Column(name = "comment_id", insertable = false, updatable = false)
    private Integer legacyId;
    @Column(name = "comment")
    private String comment;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id_fk")
    private Item item = null;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitter_id_fk")
    private EPerson submitter = null;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flagby_id_fk")
    private EPerson flagby = null;

    @Column(name = "actiondate", columnDefinition = "timestamp with time zone")
    @Temporal(TemporalType.TIMESTAMP)
    private Date actionDate = new Date();
    @Column(name = "commenttype")
    private Integer commenttype;
    @Column(name = "ratingcount")
    private Float ratingcount;
    @Column(name = "status")
    private Integer status;

    @Override
    public int getType() {
        return 0;
    }

    @Override
    public String getName() {
        return "comment";
    }

    @Override
    public Integer getLegacyId() {
        return this.legacyId;
    }

    public void setLegacyId(Integer legacyId) {
        this.legacyId = legacyId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public EPerson getSubmitter() {
        return submitter;
    }

    public void setSubmitter(EPerson submitter) {
        this.submitter = submitter;
    }

    public Date getActionDate() {
        return actionDate;
    }

    public void setActionDate(Date actionDate) {
        this.actionDate = actionDate;
    }

    public Integer getCommenttype() {
        return commenttype;
    }

    public void setCommenttype(Integer commenttype) {
        this.commenttype = commenttype;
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

    public EPerson getFlagby() {
        return flagby;
    }

    public void setFlagby(EPerson flagby) {
        this.flagby = flagby;
    }
}
