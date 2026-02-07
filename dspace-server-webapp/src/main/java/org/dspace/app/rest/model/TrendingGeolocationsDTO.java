/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model;

public class TrendingGeolocationsDTO {

    private String country;
    private String city;
    private String type;
    private String title;

    private Integer view;
    private Integer download;
    private Integer search;

    public TrendingGeolocationsDTO(String country, String city, Integer view, Integer download, Integer search) {
        this.country = country;
        this.city = city;
        this.view = view;
        this.download = download;
        this.search = search;
    }
    public TrendingGeolocationsDTO(String type, Integer view, Integer download, Integer searchnull) {
        this.type = type;
        this.view = view;
        this.download=download;
    }
    public TrendingGeolocationsDTO(String title, Integer view, Integer download) {
        this.title = title;
        this.view = view;
        this.download = download;
    }

    public TrendingGeolocationsDTO(String country, String city, String type, String title, Integer view, Integer download, Integer search) {
        this.country = country;
        this.city = city;
        this.type = type;
        this.title = title;
        this.view = view;
        this.download = download;
        this.search = search;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getView() {
        return view;
    }

    public void setView(Integer view) {
        this.view = view;
    }

    public Integer getDownload() {
        return download;
    }

    public void setDownload(Integer download) {
        this.download = download;
    }

    public Integer getSearch() {
        return search;
    }

    public void setSearch(Integer search) {
        this.search = search;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
