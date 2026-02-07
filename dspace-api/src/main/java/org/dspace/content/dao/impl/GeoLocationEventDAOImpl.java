/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao.impl;

import org.apache.logging.log4j.Logger;
import org.dspace.content.GeoLocationEvent;
import org.dspace.content.dao.GeoLocationEventDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;

import javax.persistence.Query;
import java.sql.SQLException;

public class GeoLocationEventDAOImpl extends AbstractHibernateDAO<GeoLocationEvent> implements GeoLocationEventDAO {
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(GeoLocationEventDAOImpl.class);

    protected GeoLocationEventDAOImpl() {
        super();
    }
    @Override
    public GeoLocationEvent findByLegacyId(Context context, int legacyId, Class<GeoLocationEvent> clazz) throws SQLException {
        return null;
    }

}
