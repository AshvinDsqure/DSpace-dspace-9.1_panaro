/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model;

public class ItemCardData {

  private  ItemRest itemRest;
    private String total_View;
    private String total_View_item;
    private String total_Downlode;
    private String total_Downlode_Item;
    private String total_Reader;
    private String total_Reader_item;
    private String url;
    private ViewDataPoint viewDataPoint;
    private DownlodeDatapoint downlodeDatapoint;
    private ReaderDatapoint readerDatapoint;


    public String getTotal_View() {
        return total_View;
    }

    public void setTotal_View(String total_View) {
        this.total_View = total_View;
    }

    public String getTotal_View_item() {
        return total_View_item;
    }

    public void setTotal_View_item(String total_View_item) {
        this.total_View_item = total_View_item;
    }

    public String getTotal_Downlode() {
        return total_Downlode;
    }

    public void setTotal_Downlode(String total_Downlode) {
        this.total_Downlode = total_Downlode;
    }

    public String getTotal_Downlode_Item() {
        return total_Downlode_Item;
    }

    public void setTotal_Downlode_Item(String total_Downlode_Item) {
        this.total_Downlode_Item = total_Downlode_Item;
    }

    public String getTotal_Reader() {
        return total_Reader;
    }

    public void setTotal_Reader(String total_Reader) {
        this.total_Reader = total_Reader;
    }

    public String getTotal_Reader_item() {
        return total_Reader_item;
    }

    public void setTotal_Reader_item(String total_Reader_item) {
        this.total_Reader_item = total_Reader_item;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public ViewDataPoint getViewDataPoint() {
        return viewDataPoint;
    }

    public void setViewDataPoint(ViewDataPoint viewDataPoint) {
        this.viewDataPoint = viewDataPoint;
    }

    public DownlodeDatapoint getDownlodeDatapoint() {
        return downlodeDatapoint;
    }

    public void setDownlodeDatapoint(DownlodeDatapoint downlodeDatapoint) {
        this.downlodeDatapoint = downlodeDatapoint;
    }

    public ItemRest getItemRest() {
        return itemRest;
    }

    public void setItemRest(ItemRest itemRest) {
        this.itemRest = itemRest;
    }

    public ReaderDatapoint getReaderDatapoint() {
        return readerDatapoint;
    }

    public void setReaderDatapoint(ReaderDatapoint readerDatapoint) {
        this.readerDatapoint = readerDatapoint;
    }
}
