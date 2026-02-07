/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.dmsenum;

public enum CommentStatus {
    ACTIVE(1,"active"),
    DACTIVE(2,"dactive"),
    UNDER(3,"under");
    private String text;
    private Integer id;
    CommentStatus(int id, String text) {
        this.id=id;
        this.text = text;
    }
    @Override
    public String toString() {
        return this.text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
