/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import org.dspace.app.rest.model.CollectionRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.app.rest.utils.ContextUtil;
import org.dspace.content.Collection;
import org.dspace.content.dto.CollectionCountsDTO;
import org.dspace.content.service.CollectionService;
import org.dspace.core.Context;
import org.dspace.discovery.IndexableObject;
import org.dspace.services.model.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * This is the converter from/to the Collection in the DSpace API data model and
 * the REST data model
 *
 * @author Andrea Bollini (andrea.bollini at 4science.it)
 */
@Component
public class CollectionConverter extends DSpaceObjectConverter<Collection, CollectionRest>
        implements IndexableObjectConverter<Collection, CollectionRest> {

    @Autowired
    CollectionService collectionService;

    @Override
    public CollectionRest convert(Collection collection, Projection projection) {
        Context context=getContext();
        CollectionRest resource = super.convert(collection, projection);
        resource.setArchivedItemsCount(
            collectionService.countArchivedItems(ContextUtil.obtainCurrentRequestContext(), collection));
        try {
            CollectionCountsDTO collectionCountsDTO = collectionService.getCollectionCounts(context, 256, collection.getID());
            if (collectionCountsDTO != null) {
                resource.setItemCount(collectionCountsDTO.getItemcount());
                resource.setViewCount(collectionCountsDTO.getViewcount());
            }
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        return resource;
    }

    public CollectionRest convertByHirichy(Collection collection, Projection projection) {
        Context context=getContext();
        CollectionRest resource = super.convert(collection, projection);
        resource.setArchivedItemsCount(collection.countArchivedItems(context));
        try {
            CollectionCountsDTO collectionCountsDTO= collectionService.getCollectionCounts(context,256,collection.getID());
            if(collectionCountsDTO!=null){
                resource.setItemCount(collectionCountsDTO.getItemcount());
                resource.setViewCount(collectionCountsDTO.getViewcount());
            }
            if(collection.getID()!=null) {
                List<String> communityList = collectionService.getCommunityParentHierarchy(context, collection.getID());
                if (communityList != null) {
                    Collections.reverse(communityList);
                    String singleString = String.join(" / ", communityList);
                    resource.setParentCommunityHierarchy(singleString);
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return resource;
    }

    private Context getContext() {
        Request currentRequest = requestService.getCurrentRequest();
        if (currentRequest != null) {
            return ContextUtil.obtainContext(currentRequest.getHttpServletRequest());
        }
        return null;
    }

    @Override
    protected CollectionRest newInstance() {
        return new CollectionRest();
    }

    @Override
    public Class<org.dspace.content.Collection> getModelClass() {
        return org.dspace.content.Collection.class;
    }

    @Override
    public boolean supportsModel(IndexableObject idxo) {
        return idxo.getIndexedObject() instanceof Collection;
    }
}
