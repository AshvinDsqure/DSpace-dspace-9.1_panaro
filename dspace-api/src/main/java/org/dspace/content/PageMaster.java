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

import java.util.ArrayList;
import java.util.List;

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
@Table(name = "pagemaster")
public class PageMaster extends DSpaceObject{
    /**
     * Wild card for Dublin Core metadata qualifiers/languages
     */
    public static final String ANY = "*";
    @Column(name = "mastername")
    private String mastername;
    @Column(name = "isdelete")
    private Boolean isdelete =false;

    @OneToMany(fetch = FetchType.LAZY,mappedBy = "pagemaster",cascade = { CascadeType.ALL})
    private List<PageDetail> pageDetails =new ArrayList<>();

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
        return "pagemaster";
    }

    public String getMastername() {
        return mastername;
    }

    public void setMastername(String mastername) {
        this.mastername = mastername;
    }
}
