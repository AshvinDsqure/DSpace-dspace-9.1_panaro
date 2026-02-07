/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model;

import java.util.ArrayList;
import java.util.List;

public class ViewDataPoint {

    private  String name;
    private  List<Series>series=new ArrayList<>();

   public  List<Dataset> getDatasetList(int type){
        int d=0;
        if(type==0){
            d=8;
        }else  if(type==1){
            d=30;
        }else if(type==2){
            d=100;
        }
       List<Dataset> viewDataPoints=new
               ArrayList<>();
       Dataset dataset=new Dataset();
       dataset.setLabel("View");
       dataset.setData(getDataList(d));
       dataset.setBackgroundColor("transparent");
       dataset.setPointBackgroundColor("#1F3F5E");
       dataset.setBorderColor("#1F3F5E");
       dataset.setBorderWidth("3");
       dataset.setPointRadius("2");
       viewDataPoints.add(dataset);
       return viewDataPoints;
    }
    public  List<String> getDataList(int type){
        List<String> data=new
                ArrayList<>();
        for (int i=0;i<type;i++){
            data.add(String.valueOf(i));
        }
        return data;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Series> getSeries() {
        return series;
    }

    public void setSeries(List<Series> series) {
        this.series = series;
    }
}
