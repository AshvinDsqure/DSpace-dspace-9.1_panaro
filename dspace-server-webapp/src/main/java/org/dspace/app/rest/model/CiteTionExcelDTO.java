/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model;

public class CiteTionExcelDTO {

    private  String title;
    private  String author;
    private  String Date;
    private  String Department;
    private  String language;
    private  String link;
    private  String location;
    private  String organization;
    private  String source;
    private  String subject;
    private  String type;
    private  String description;
    private  String identifier;
    //new added

    private  String collection;
    private  String dc_bibliographicCitation_issue;
    private  String dc_bibliographicCitation_title;
    private  String dc_bibliographicCitation_volume;
    private  String dc_contributor_author;
    private  String dc_coverage_spatial;
    private  String dc_date_issued;
    private  String dc_description_abstract;
    private  String dc_description_refereed;
    private  String dc_description_status;
    private String dc_format_pagerange;
    private String dc_identifier_doi;
    private String dc_identifier_uri;
    private String dc_language_iso;
    private String dc_relation_uri;
    private String dc_rights_uri;
    private String dc_rights;
    private String dc_subject_other;
    private String dc_title;
    private String dc_type;
    private String html_description_abstract;
    private String refterms_dateFOA;

    public String getCollection() {
        return collection;
    }

    public void setCollection(String collection) {
        this.collection = collection;
    }

    public String getDc_bibliographicCitation_issue() {
        return dc_bibliographicCitation_issue;
    }

    public void setDc_bibliographicCitation_issue(String dc_bibliographicCitation_issue) {
        this.dc_bibliographicCitation_issue = dc_bibliographicCitation_issue;
    }

    public String getDc_bibliographicCitation_title() {
        return dc_bibliographicCitation_title;
    }

    public void setDc_bibliographicCitation_title(String dc_bibliographicCitation_title) {
        this.dc_bibliographicCitation_title = dc_bibliographicCitation_title;
    }

    public String getDc_bibliographicCitation_volume() {
        return dc_bibliographicCitation_volume;
    }

    public void setDc_bibliographicCitation_volume(String dc_bibliographicCitation_volume) {
        this.dc_bibliographicCitation_volume = dc_bibliographicCitation_volume;
    }

    public String getDc_contributor_author() {
        return dc_contributor_author;
    }

    public void setDc_contributor_author(String dc_contributor_author) {
        this.dc_contributor_author = dc_contributor_author;
    }

    public String getDc_coverage_spatial() {
        return dc_coverage_spatial;
    }

    public void setDc_coverage_spatial(String dc_coverage_spatial) {
        this.dc_coverage_spatial = dc_coverage_spatial;
    }

    public String getDc_date_issued() {
        return dc_date_issued;
    }

    public void setDc_date_issued(String dc_date_issued) {
        this.dc_date_issued = dc_date_issued;
    }

    public String getDc_description_abstract() {
        return dc_description_abstract;
    }

    public void setDc_description_abstract(String dc_description_abstract) {
        this.dc_description_abstract = dc_description_abstract;
    }

    public String getDc_description_refereed() {
        return dc_description_refereed;
    }

    public void setDc_description_refereed(String dc_description_refereed) {
        this.dc_description_refereed = dc_description_refereed;
    }

    public String getDc_description_status() {
        return dc_description_status;
    }

    public void setDc_description_status(String dc_description_status) {
        this.dc_description_status = dc_description_status;
    }

    public String getDc_format_pagerange() {
        return dc_format_pagerange;
    }

    public void setDc_format_pagerange(String dc_format_pagerange) {
        this.dc_format_pagerange = dc_format_pagerange;
    }

    public String getDc_identifier_doi() {
        return dc_identifier_doi;
    }

    public void setDc_identifier_doi(String dc_identifier_doi) {
        this.dc_identifier_doi = dc_identifier_doi;
    }

    public String getDc_identifier_uri() {
        return dc_identifier_uri;
    }

    public void setDc_identifier_uri(String dc_identifier_uri) {
        this.dc_identifier_uri = dc_identifier_uri;
    }

    public String getDc_language_iso() {
        return dc_language_iso;
    }

    public void setDc_language_iso(String dc_language_iso) {
        this.dc_language_iso = dc_language_iso;
    }

    public String getDc_relation_uri() {
        return dc_relation_uri;
    }

    public void setDc_relation_uri(String dc_relation_uri) {
        this.dc_relation_uri = dc_relation_uri;
    }

    public String getDc_rights_uri() {
        return dc_rights_uri;
    }

    public void setDc_rights_uri(String dc_rights_uri) {
        this.dc_rights_uri = dc_rights_uri;
    }

    public String getDc_rights() {
        return dc_rights;
    }

    public void setDc_rights(String dc_rights) {
        this.dc_rights = dc_rights;
    }

    public String getDc_subject_other() {
        return dc_subject_other;
    }

    public void setDc_subject_other(String dc_subject_other) {
        this.dc_subject_other = dc_subject_other;
    }

    public String getDc_title() {
        return dc_title;
    }

    public void setDc_title(String dc_title) {
        this.dc_title = dc_title;
    }

    public String getDc_type() {
        return dc_type;
    }

    public void setDc_type(String dc_type) {
        this.dc_type = dc_type;
    }

    public String getHtml_description_abstract() {
        return html_description_abstract;
    }

    public void setHtml_description_abstract(String html_description_abstract) {
        this.html_description_abstract = html_description_abstract;
    }

    public String getRefterms_dateFOA() {
        return refterms_dateFOA;
    }

    public void setRefterms_dateFOA(String refterms_dateFOA) {
        this.refterms_dateFOA = refterms_dateFOA;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDate() {
        return Date;
    }

    public void setDate(String date) {
        Date = date;
    }

    public String getDepartment() {
        return Department;
    }

    public void setDepartment(String department) {
        Department = department;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}
