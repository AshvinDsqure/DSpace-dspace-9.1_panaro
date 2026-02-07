/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model;

public class PageDetailRest extends DSpaceObjectRest {
    public static final String NAME = "pagedetail";
    public static final String PLURAL_NAME = "pagedetails";
    public static final String CATEGORY ="pagedetail";
    private Integer legacyId;

    private String texteditor;
    private Integer index;
    private String status;
    private Boolean isdelete =false;
    private String question;
    private String answers;
    private PageMasterRest pagemasterRest;


    public Integer getLegacyId() {
        return legacyId;
    }

    public void setLegacyId(Integer legacyId) {
        this.legacyId = legacyId;
    }


    @Override
    public String getTypePlural() {
        return PLURAL_NAME;
    }

    @Override
    public String getCategory() {
        return CATEGORY;
    }

    @Override
    public String getType() {
        return NAME;
    }


    public String getTexteditor() {
        return texteditor;
    }

    public void setTexteditor(String texteditor) {
        this.texteditor = texteditor;
    }

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getIsdelete() {
        return isdelete;
    }

    public void setIsdelete(Boolean isdelete) {
        this.isdelete = isdelete;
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

    public PageMasterRest getPagemasterRest() {
        return pagemasterRest;
    }

    public void setPagemasterRest(PageMasterRest pagemasterRest) {
        this.pagemasterRest = pagemasterRest;
    }
}
