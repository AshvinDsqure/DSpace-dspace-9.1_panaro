/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dto;

public class CommunityCountDTO {

    private Integer collectioncount;
    private Integer subcommunitycount;
    private Integer itemcount;
    private Integer viewcount;

    public Integer getCollectioncount() {
        return collectioncount;
    }

    public void setCollectioncount(Integer collectioncount) {
        this.collectioncount = collectioncount;
    }

    public Integer getSubcommunitycount() {
        return subcommunitycount;
    }

    public void setSubcommunitycount(Integer subcommunitycount) {
        this.subcommunitycount = subcommunitycount;
    }

    public Integer getItemcount() {
        return itemcount;
    }

    public void setItemcount(Integer itemcount) {
        this.itemcount = itemcount;
    }

    public Integer getViewcount() {
        return viewcount;
    }

    public void setViewcount(Integer viewcount) {
        this.viewcount = viewcount;
    }
}
