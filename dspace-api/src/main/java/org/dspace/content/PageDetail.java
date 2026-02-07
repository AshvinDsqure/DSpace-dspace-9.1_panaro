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
@Table(name = "pagedetail")
public class PageDetail extends DSpaceObject{
    /**
     * Wild card for Dublin Core metadata qualifiers/languages
     */
    public static final String ANY = "*";

    @Column(name = "texteditor")
    private String texteditor;

    @Column(name = "createddate", columnDefinition = "timestamp with time zone")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createddate = new Date();

    @Column(name = "index")
    private Integer index;

    @Column(name = "status")
    private String status;

    @Column(name = "isdelete")
    private Boolean isdelete =false;

    @Column(name = "question")
    private String question;
    @Column(name = "answers")
    private String answers;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pagemaster")
    private PageMaster pagemaster;

    public Boolean getIsdelete() {
        return isdelete;
    }
    public void setIsdelete(Boolean isdelete) {
        this.isdelete = isdelete;
    }
    @Override
    public int getType() {
        return 0;
    }
    @Override
    public String getName() {
        return "HtmlPage";
    }

    public String getTexteditor() {
        return texteditor;
    }

    public void setTexteditor(String texteditor) {
        this.texteditor = texteditor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateddate() {
        return createddate;
    }

    public void setCreateddate(Date createddate) {
        this.createddate = createddate;
    }

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public PageMaster getPagemaster() {
        return pagemaster;
    }

    public void setPagemaster(PageMaster pagemaster) {
        this.pagemaster = pagemaster;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswers() {
        return answers;
    }

    public void setAnswers(String answers) {
        this.answers = answers;
    }
}
