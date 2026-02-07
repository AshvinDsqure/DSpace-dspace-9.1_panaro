/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dto;

import java.util.UUID;

public class DSpaceObjectCountDTO {
    private UUID dspaceobjectid;
    private int counts;
    private int view;
    private int totalview;
    private int download;
    private int totaldownload;
    private String title;

    private String contryname;

    public DSpaceObjectCountDTO() {

    }
    public DSpaceObjectCountDTO(UUID dspaceobjectid, int counts) {
        this.dspaceobjectid = dspaceobjectid;
        this.counts = counts;
    }

    public DSpaceObjectCountDTO(UUID dspaceobjectid, int view, int totalview, int download, int totaldownload) {
        this.dspaceobjectid = dspaceobjectid;
        this.view = view;
        this.totalview = totalview;
        this.download = download;
        this.totaldownload = totaldownload;
    }

    public DSpaceObjectCountDTO(UUID dspaceobjectid, String countryname, int view, int download) {
        this.dspaceobjectid = dspaceobjectid;
        this.contryname=countryname;
        this.view = view;
        this.download = download;

    }

    // Getters and setters
    public UUID getDspaceobjectid() {
        return dspaceobjectid;
    }

    public void setDspaceobjectid(UUID dspaceobjectid) {
        this.dspaceobjectid = dspaceobjectid;
    }

    public int getCounts() {
        return counts;
    }

    public void setCounts(int counts) {
        this.counts = counts;
    }

    public int getView() {
        return view;
    }

    public void setView(int view) {
        this.view = view;
    }

    public int getTotalview() {
        return totalview;
    }

    public void setTotalview(int totalview) {
        this.totalview = totalview;
    }

    public int getDownload() {
        return download;
    }

    public void setDownload(int download) {
        this.download = download;
    }

    public int getTotaldownload() {
        return totaldownload;
    }

    public void setTotaldownload(int totaldownload) {
        this.totaldownload = totaldownload;
    }

    public String getContryname() {
        return contryname;
    }

    public void setContryname(String contryname) {
        this.contryname = contryname;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
