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

public class ReaderDatapoint {

    private List<String> lablels=new ArrayList<>();
    private  List<Dataset>datasets=new ArrayList<>();
    private  String count;

    public List<String> getLablels() {
        return lablels;
    }

    public void setLablels(List<String> lablels) {
        this.lablels = lablels;
    }

    public List<Dataset> getDatasets() {
        return datasets;
    }

    public void setDatasets(List<Dataset> datasets) {
        this.datasets = datasets;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }
}
