/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import org.dspace.app.rest.model.CommunityRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.app.rest.utils.ContextUtil;
import org.dspace.content.Community;
import org.dspace.content.dto.CommunityCountDTO;
import org.dspace.content.service.CommunityService;
import org.dspace.core.Context;
import org.dspace.discovery.IndexableObject;
import org.dspace.services.model.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.SQLException;

/**
 * This is the converter from/to the community in the DSpace API data model and
 * the REST data model
 *
 * @author Andrea Bollini (andrea.bollini at 4science.it)
 */
@Component
public class CommunityConverter
        extends DSpaceObjectConverter<Community, CommunityRest>
        implements IndexableObjectConverter<Community, CommunityRest> {

    @Autowired
    CommunityService communityService;


    public CommunityRest convert(Community community, Projection projection) {
        Context context = getContext();
        CommunityRest resource = super.convert(community, projection);
        resource.setArchivedItemsCount(community.countArchivedItems(context));
        try {
            CommunityCountDTO communityCountDTO = communityService.getCommunityCounts(context, 256, community.getID());
            if (communityCountDTO != null) {
                resource.setSubCommunityCount(communityCountDTO.getSubcommunitycount());
                resource.setCollectionCount(communityCountDTO.getCollectioncount());
                resource.setItemCount(communityCountDTO.getItemcount());
                resource.setViewCount(communityCountDTO.getViewcount());
            }
        } catch (SQLException e) {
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

    public CommunityRest convertbyname(Community community, Projection projection) {
        CommunityRest rest = new CommunityRest();
        rest.setUuid(community.getID().toString());
        if (community.getName() != null) {
            rest.setName(community.getName());
        }
        return rest;
    }

    public CommunityRest convertbyfindAdminAuthorized(Community community, Projection projection) {
        Context context = getContext();
        CommunityRest resource = new CommunityRest();

        try {
            CommunityCountDTO communityCountDTO = communityService.getCommunityCounts(context, 256, community.getID());
            if (communityCountDTO != null) {
                resource.setSubCommunityCount(communityCountDTO.getSubcommunitycount());
                resource.setCollectionCount(communityCountDTO.getCollectioncount());
                resource.setItemCount(communityCountDTO.getItemcount());
                resource.setViewCount(communityCountDTO.getViewcount());
                resource.setArchivedItemsCount(communityCountDTO.getItemcount());
            }
            if (community.getID() != null) {
                resource.setUuid(community.getID().toString());
            }
            if (community.getName() != null) {
                resource.setName(community.getName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resource;
    }

    public CommunityRest convertbyTop(Community community, Projection projection) {
        Context context = getContext();
        CommunityRest resource = super.convert(community, projection);

        try {
            CommunityCountDTO communityCountDTO = communityService.getCommunityCounts(context, 256, community.getID());
            if (communityCountDTO != null) {
                resource.setSubCommunityCount(communityCountDTO.getSubcommunitycount());
                resource.setCollectionCount(communityCountDTO.getCollectioncount());
                resource.setItemCount(communityCountDTO.getItemcount());
                resource.setViewCount(communityCountDTO.getViewcount());
                resource.setArchivedItemsCount(communityCountDTO.getItemcount());
            }
            if (community.getID() != null) {
                resource.setUuid(community.getID().toString());
            }
            if (community.getName() != null) {
                resource.setName(community.getName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resource;
    }

    @Override
    protected CommunityRest newInstance() {
        return new CommunityRest();
    }

    @Override
    public Class<Community> getModelClass() {
        return Community.class;
    }

    @Override
    public boolean supportsModel(IndexableObject idxo) {
        return idxo.getIndexedObject() instanceof Community;
    }
}
