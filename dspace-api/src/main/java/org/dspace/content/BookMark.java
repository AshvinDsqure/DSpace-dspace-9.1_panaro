/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import org.dspace.eperson.EPerson;


import java.util.Date;

/**
 * Class representing an item in DSpace.
 * <P>
 * This class holds in memory the item Dublin Core metadata, the bundles in the
 * item, and the bitstreams in those bundles. When modifying the item, if you
 * modify the Dublin Core or the "in archive" flag, you must call
 * <code>update</code> for the changes to be written to the database.
 * Creating, adding or removing bundles or bitstreams has immediate effect in
 * the database.
 *
 * @author Robert Tansley
 * @author Martin Hald
 */
@Entity
@Table(name = "bookmark")
public class BookMark extends DSpaceObject implements DSpaceObjectLegacySupport {
    /**
     * Wild card for Dublin Core metadata qualifiers/languages
     */
    public static final String ANY = "*";
    @Column(name = "bookmark_id", insertable = false, updatable = false)
    private Integer legacyId;
    @Column(name = "bookmarkname")
    private String bookmarkname;
    @Column(name = "status")
    private String status;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id_fk")
    private Item item = null;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitter_id_fk")
    private EPerson submitter = null;
    @Column(name = "actiondate", columnDefinition = "timestamp with time zone")
    @Temporal(TemporalType.TIMESTAMP)
    private Date actionDate = new Date();

    @Override
    public int getType() {
        return 0;
    }

    @Override
    public String getName() {
        return "bookmark";
    }

    @Override
    public Integer getLegacyId() {
        return this.legacyId;
    }

    public void setLegacyId(Integer legacyId) {
        this.legacyId = legacyId;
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
    public String getBookmarkname() {
        return bookmarkname;
    }

    public void setBookmarkname(String bookmarkname) {
        this.bookmarkname = bookmarkname;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
