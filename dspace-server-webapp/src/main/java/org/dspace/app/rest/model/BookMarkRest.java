/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BookMarkRest extends  DSpaceObjectRest{
    public static final String NAME = "bookmark";
    public static final String PLURAL_NAME = "bookmarks";
    public static final String CATEGORY = RestAddressableModel.BOOKMARK;
    public static final String GROUPS = "groups";
    private Integer legacyId;

    @JsonProperty
    private String bookmarkname;
    @JsonProperty

    private String status;
    @JsonProperty
    private EPersonRest submitterRest = null;
    @JsonProperty
    private ItemRest itemRest = null;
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
