/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;



import org.dspace.eperson.EPerson;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import java.util.Date;
import java.util.UUID;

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
@Table(name = "event")
public class Event extends DSpaceObject {
    /**
     * Wild card for Dublin Core metadata qualifiers/languages
     */
    public static final String ANY = "*";
    @Column(name = "title")
    private String title;
    @Column(name = "action_date", columnDefinition = "timestamp with time zone")
    @Temporal(TemporalType.TIMESTAMP)
    private Date actiondate = new Date();

   @Column(name = "dspaceobjectid")
    public UUID dspaceobjectid;

    @Column(name = "action")
    private Integer action;
    @Column(name = "dspaceobjecttype")
    private Integer dspaceobjecttype;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parencollection")
    private Collection parencollection;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parencommunity")
    private Community parencommunity;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geolocationeventid")
    private GeoLocationEvent geolocationeventid;
    @Column(name = "event_id")
    private Integer eventid;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userid")
    private EPerson userid;
    @Column(name = "documenttype")
    private Integer documenttype;
    @Column(name = "usertype")
    private String usertype;
    @Column(name = "schoolname")
    private String schoolname;
    @Column(name = "province")
    private String province;



    @Override
    public int getType() {
        return 0;
    }

    @Override
    public String getName() {
        return "event";
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getActiondate() {
        return actiondate;
    }

    public void setActiondate(Date actiondate) {
        this.actiondate = actiondate;
    }

    public UUID getDspaceobjectid() {
        return dspaceobjectid;
    }

    public void setDspaceobjectid(UUID dspaceobjectid) {
        this.dspaceobjectid = dspaceobjectid;
    }

    public Integer getAction() {
        return action;
    }

    public void setAction(Integer action) {
        this.action = action;
    }

    public Integer getDspaceobjecttype() {
        return dspaceobjecttype;
    }

    public void setDspaceobjecttype(Integer dspaceobjecttype) {
        this.dspaceobjecttype = dspaceobjecttype;
    }

    public Collection getParencollection() {
        return parencollection;
    }

    public void setParencollection(Collection parencollection) {
        this.parencollection = parencollection;
    }

    public Community getParencommunity() {
        return parencommunity;
    }

    public void setParencommunity(Community parencommunity) {
        this.parencommunity = parencommunity;
    }

    public GeoLocationEvent getGeolocationeventid() {
        return geolocationeventid;
    }
    public void setGeolocationeventid(GeoLocationEvent geolocationeventid) {
        this.geolocationeventid = geolocationeventid;
    }

    public Integer getEventid() {
        return eventid;
    }

    public void setEventid(Integer eventid) {
        this.eventid = eventid;
    }

    public EPerson getUserid() {
        return userid;
    }

    public void setUserid(EPerson userid) {
        this.userid = userid;
    }

    public Integer getDocumenttype() {
        return documenttype;
    }
    public void setDocumenttype(Integer documenttype) {
        this.documenttype = documenttype;
    }

    public String getUsertype() {
        return usertype;
    }

    public void setUsertype(String usertype) {
        this.usertype = usertype;
    }

    public String getSchoolname() {
        return schoolname;
    }

    public void setSchoolname(String schoolname) {
        this.schoolname = schoolname;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }
}
