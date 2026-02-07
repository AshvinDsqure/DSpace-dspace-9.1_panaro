/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */

package org.dspace.content;

import org.apache.logging.log4j.Logger;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.dao.GeoLocationEventDAO;
import org.dspace.content.service.GeoLocationEventService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class GeoLocationEventServiceImpl extends DSpaceObjectServiceImpl<GeoLocationEvent> implements GeoLocationEventService {
    /**
     * log4j category
     */
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(GeoLocationEventServiceImpl.class);
    @Autowired(required = true)
    protected GeoLocationEventDAO GeoLocationEventDAO;
    protected GeoLocationEventServiceImpl() {
        super();
    }
    @Override
    public GeoLocationEvent findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }
    @Override
    public GeoLocationEvent findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }
    @Override
    public void updateLastModified(Context context, GeoLocationEvent dso) throws SQLException, AuthorizeException {
        update(context, dso);
        //Also fire a modified GeoLocationEvent since the item HAS been modified
        //context.addGeoLocationEvent(new GeoLocationEvent(GeoLocationEvent.ANY, Constants.ITEM, dso.getID(), null, getIdentifiers(context, dso)));
    }
    @Override
    public void delete(Context context, GeoLocationEvent dso) throws SQLException, AuthorizeException, IOException {
        GeoLocationEventDAO.delete(context,dso);
    }
    @Override
    public int getSupportsTypeConstant() {
        return 0;
    }
    @Override
    public GeoLocationEvent find(Context context, UUID uuid) throws SQLException {
        return GeoLocationEventDAO.findByID(context, GeoLocationEvent.class,uuid);
    }
    public void update(Context context, GeoLocationEvent GeoLocationEvent) throws SQLException, AuthorizeException {
        this.GeoLocationEventDAO.save(context, GeoLocationEvent);
    }
}