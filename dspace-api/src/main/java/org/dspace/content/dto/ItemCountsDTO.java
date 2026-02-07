/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */

package org.dspace.content.dto;

public class ItemCountsDTO {

private Integer commentcount;
private Integer ratingcount;
private Integer ratinavg;
private Integer viewcount;
private Integer totaldownload;
private Integer bitstreamcount;

    public Integer getCommentcount() {
        return commentcount;
    }

    public void setCommentcount(Integer commentcount) {
        this.commentcount = commentcount;
    }

    public Integer getRatingcount() {
        return ratingcount;
    }

    public void setRatingcount(Integer ratingcount) {
        this.ratingcount = ratingcount;
    }

    public Integer getRatinavg() {
        return ratinavg;
    }

    public void setRatinavg(Integer ratinavg) {
        this.ratinavg = ratinavg;
    }

    public Integer getViewcount() {
        return viewcount;
    }

    public void setViewcount(Integer viewcount) {
        this.viewcount = viewcount;
    }

    public Integer getTotaldownload() {
        return totaldownload;
    }

    public void setTotaldownload(Integer totaldownload) {
        this.totaldownload = totaldownload;
    }

    public Integer getBitstreamcount() {
        return bitstreamcount;
    }

    public void setBitstreamcount(Integer bitstreamcount) {
        this.bitstreamcount = bitstreamcount;
    }
}
