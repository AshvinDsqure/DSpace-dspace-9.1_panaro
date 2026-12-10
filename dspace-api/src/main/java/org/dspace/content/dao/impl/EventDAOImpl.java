/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao.impl;

import jakarta.persistence.Query;
import org.apache.logging.log4j.Logger;
import org.dspace.content.Collection;
import org.dspace.content.Community;
import org.dspace.content.Event;
import org.dspace.content.MetadataField;
import org.dspace.content.dao.EventDAO;
import org.dspace.content.dto.DSpaceObjectCountDTO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;
import org.dspace.eperson.EPerson;
import org.dspace.util.DateUtils;
import org.hibernate.type.StandardBasicTypes;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class EventDAOImpl extends AbstractHibernateDAO<Event> implements EventDAO {
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(EventDAOImpl.class);
    protected EventDAOImpl() {
        super();
    }

    @Override
    public Event findByLegacyId(Context context, int legacyId, Class<Event> clazz) throws SQLException {
        return null;
    }

    @Override
    public int countByItemId(Context context, UUID itemid) throws SQLException {
        Query query = createQuery(context,
                "select count(i) from Event i  " +
                        "WHERE i.dspaceobjectid=:dspaceobjectid and action=:action");
        query.setParameter("dspaceobjectid", itemid);
        query.setParameter("action", 256);
        return count(query);
    }


    @Override
    public int countItemByType(Context context, Integer action, Integer type) throws SQLException {
        //type 0 for week
        //type 1 for month
        //type 2 for years
        try {
            if (type == 0) {
                Query query = createQuery(context,
                        "select count(i) from Event i  " +
                                "WHERE action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("action", action);
                return count(query);
            } else if (type == 1) {
                Query query = createQuery(context,
                        "select count(i) from Event i  " +
                                "WHERE action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("action", action);
                return count(query);
            } else if (type == 2) {
                Query query = createQuery(context,
                        "select count(i) from Event i  " +
                                "WHERE action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("action", action);
                return count(query);
            } else {
                Query query = createQuery(context,
                        "select count(i) from Event i where action=:action");
                query.setParameter("action", action);
                return count(query);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int countItemByDateTypeandCountry(Context context, Integer action, Integer datetype,String type,UUID collectionorcomunityid,String country) throws SQLException {
        try {
            if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.parencommunity.id=:parencommunity and  g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setParameter("country", country);
                    return count(query);
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.parencommunity.id=:parencommunity and g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    return count(query);
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.parencommunity.id=:parencommunity and g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    return count(query);
                } else {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g  where i.parencommunity=:parencommunity and g.country=:country and  action=:action");
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    return count(query);
                }
            }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.parencollection.id=:parencollection and g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    query.setParameter("parencollection", collectionorcomunityid);
                    return count(query);
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.parencollection.id=:parencollection and  g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    query.setParameter("parencollection", collectionorcomunityid);
                    return count(query);
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.parencollection.id=:parencollection and  g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    query.setParameter("parencollection", collectionorcomunityid);
                    return count(query);
                } else {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g  where i.parencollection.id=:parencollection and  g.country=:country and  action=:action ");
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    query.setParameter("parencollection", collectionorcomunityid);
                    return count(query);
                }
            }else{
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    return count(query);
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    return count(query);
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g " +
                                    "WHERE g.country=:country and  i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    return count(query);
                } else {
                    Query query = createQuery(context,
                            "select count(i) from Event i LEFT JOIN i.geolocationeventid g  where g.country=:country and  action=:action");
                    query.setParameter("action", action);
                    query.setParameter("country", country);
                    return count(query);
                }}
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int countByCollectionid(Context context, Collection collection) throws SQLException {
        Query query = createQuery(context,
                "select count(i) from Event i  " +
                        "WHERE i.parencollection=:parencollection and action=:action");
        query.setParameter("parencollection", collection);
        query.setParameter("action", 256);
        return count(query);
    }

    @Override
    public int countByCommunityid(Context context, Community community) throws SQLException {
        Query query = createQuery(context,
                "select count(i) from Event i  " +
                        "WHERE i.parencommunity=:parencommunity");
        query.setParameter("parencommunity", community);
        return count(query);
    }
    @Override
    public List<DSpaceObjectCountDTO> getTopViewItemCount(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        try {
            if (type != null && type.equalsIgnoreCase("community") && collectionorcomunityid != null) {
                if (datetype == 0) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            " AND parencommunity = '" + collectionorcomunityid + "'\n" +
                            " AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFWeek());
                    query.setParameter("etdate", DateUtils.getEndDateOFWeek());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);

                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;
                } else if (datetype == 1) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            " AND parencommunity = '" + collectionorcomunityid + "'\n" +
                            " AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFMonth());
                    query.setParameter("etdate", DateUtils.getEndDateOFMonth());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);

                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;

                } else if (datetype == 2) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            " AND parencommunity = '" + collectionorcomunityid + "'\n" +
                            " AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFYears());
                    query.setParameter("etdate", DateUtils.getEndDateOFYears());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);

                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;

                } else {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            "AND parencommunity = '" + collectionorcomunityid + "'\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);


                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;
                }
            } else if (type != null && type.equalsIgnoreCase("collection") && collectionorcomunityid != null) {
                if (datetype == 0) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            " AND parencollection = '" + collectionorcomunityid + "'\n" +
                            " AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFWeek());
                    query.setParameter("etdate", DateUtils.getEndDateOFWeek());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);

                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;
                } else if (datetype == 1) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            " AND parencollection = '" + collectionorcomunityid + "'\n" +
                            " AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFMonth());
                    query.setParameter("etdate", DateUtils.getEndDateOFMonth());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);

                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;

                } else if (datetype == 2) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            " AND parencollection = '" + collectionorcomunityid + "'\n" +
                            " AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFYears());
                    query.setParameter("etdate", DateUtils.getEndDateOFYears());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);

                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;

                } else {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) " +
                            "AND parencollection = '" + collectionorcomunityid + "'\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);


                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;
                }
            } else {
                if (datetype == 0) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFWeek());
                    query.setParameter("etdate", DateUtils.getEndDateOFWeek());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);


                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;
                } else if (datetype == 1) {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFMonth());
                    query.setParameter("etdate", DateUtils.getEndDateOFMonth());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);


                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;

                } else if (datetype == 2) {

                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                    Query query = createSQLQuery(context, sql.toString());
                    query.setParameter("stdate", DateUtils.getStartDateOFYears());
                    query.setParameter("etdate", DateUtils.getEndDateOFYears());


                    //System.out.println("sql:::::::"+sql.toString());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);


                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;

                } else {
                    StringBuffer sql = new StringBuffer("SELECT e.dspaceobjectid,\n" +
                            "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count, -- Views in date range\n" +
                            "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count, -- Downloads in date range\n" +
                            "COALESCE(tv.total_view_count, 0) AS total_view_count, -- Total views (all-time) with NULL handling\n" +
                            "COALESCE(td.total_download_count, 0) AS total_download_count\n" +
                            "FROM Event e LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                            "FROM Event WHERE action = 256 GROUP BY dspaceobjectid) AS tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                            "LEFT JOIN (SELECT  dspaceobjectid,SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                            "FROM  Event WHERE action = 4096 GROUP BY dspaceobjectid ) AS td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                            "WHERE e.action IN (256, 4096) \n" +
                            "GROUP BY  e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                            "ORDER BY view_count DESC\n" +
                            "LIMIT " + top);

                   Query query = createSQLQuery(context, sql.toString());
                    query.unwrap(org.hibernate.query.NativeQuery.class)
                            .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                            .addScalar("view_count", StandardBasicTypes.INTEGER)
                            .addScalar("download_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_view_count", StandardBasicTypes.INTEGER)
                            .addScalar("total_download_count", StandardBasicTypes.INTEGER);


                    // Set the expected return type explicitly
                    List<Object[]> results = query.getResultList();
                    List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                    for (Object[] result : results) {
                        UUID dspaceObjectId = (UUID) result[0];
                        // Integer count = (Integer) result[1];
                        Integer view = (Integer) result[1];
                        Integer download_count = (Integer) result[2];
                        Integer total_view_count = (Integer) result[3];
                        Integer total_download_count = (Integer) result[4];
                        DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, view, total_view_count, download_count, total_download_count);
                        dtoList.add(dto);
                    }
                    return dtoList;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

        @Override
        public List<DSpaceObjectCountDTO> getTopDownloadCount(Context context, Integer top) throws SQLException {

            StringBuffer sql = new StringBuffer("SELECT \n" +
                    "    e.dspaceobjectid,\n" +
                    "    COUNT(*) AS download_count\n" +
                    "FROM Event e\n" +
                    "WHERE e.action = 4096\n" +
                    " GROUP BY e.dspaceobjectid\n" +
                    " ORDER BY download_count DESC\n" +
                    " LIMIT " + top);


            Query query = createSQLQuery(context, sql.toString());
            query.unwrap(org.hibernate.query.NativeQuery.class)
                    .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                    .addScalar("download_count", StandardBasicTypes.INTEGER);

            List<Object[]> results = query.getResultList();
            List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
            for (Object[] result : results) {
                UUID dspaceObjectId = (UUID) result[0];
                Integer download_count = (Integer) result[1];
                download_count = download_count != null ? download_count : 0;
                DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, 0, 0, download_count, 0);
                dtoList.add(dto);
            }
            return dtoList;
        }

    @Override
    public List<String> getTopViewItemCountByCountry(Context context, Integer action, Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException {
        try {
            if(type!=null&&type.equalsIgnoreCase("collection")){
                if(datetype==0){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencollection.id=:parencollection " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else if(datetype==1){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencollection.id=:parencollection " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setMaxResults(top);
                    return query.getResultList();

                }else if(datetype==2){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencollection.id=:parencollection " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setMaxResults(top);
                    return query.getResultList();

                }else{
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencollection.id=:parencollection " );
                    query.setParameter("action", action);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return query.getResultList();
                }
            }else if(type!=null&&type.equalsIgnoreCase("community")){
                if(datetype==0){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencommunity.id=:parencommunity " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else if(datetype==1){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencommunity.id=:parencommunity " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else if(datetype==2){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencommunity.id=:parencommunity " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else{
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.parencommunity.id=:parencommunity ");
                    query.setParameter("action", action);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return query.getResultList();
                }
            }
            else if(type!=null&&type.equalsIgnoreCase("item")){
                if(datetype==0){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.dspaceobjectid=:dspaceobjectid " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("dspaceobjectid", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else if(datetype==1){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.dspaceobjectid=:dspaceobjectid " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("dspaceobjectid", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else if(datetype==2){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.dspaceobjectid=:dspaceobjectid " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("dspaceobjectid", collectionorcomunityid);
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else{
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "And i.dspaceobjectid=:parencommunity ");
                    query.setParameter("action", action);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return query.getResultList();
                }
            }

            else {
                if(datetype==0){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else if(datetype==1){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else if(datetype==2){
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate ");
                    query.setParameter("action", action);
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setMaxResults(top);
                    return query.getResultList();
                }else{
                    Query query = createQuery(context,
                            "SELECT DISTINCT g.country " +
                                    "FROM Event i " +
                                    "LEFT JOIN i.geolocationeventid g " +
                                    "WHERE i.action = :action");
                    query.setParameter("action", action);
                    query.setMaxResults(top);
                    return query.getResultList();
                }
            }


        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<String> getTopViewItemCountBytitle(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String title) throws SQLException {
        if(datetype==0){
            StringBuffer sql =new StringBuffer("SELECT DISTINCT g.country " +
                    "FROM Event i " +
                    "LEFT JOIN i.geolocationeventid g " +
                    "WHERE i.action = :action " +
                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
            if(title!=null){
                sql.append(" AND i.title=:title");
            }
            Query query = createQuery(context,sql.toString());
            if(title!=null){
                query.setParameter("title", title);
            }
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFWeek());
            query.setParameter("endDate", DateUtils.getEndDateOFWeek());
            query.setMaxResults(top);
            return query.getResultList();
        }else if(datetype==1){
            StringBuffer sql =new StringBuffer("SELECT DISTINCT g.country " +
                    "FROM Event i " +
                    "LEFT JOIN i.geolocationeventid g " +
                    "WHERE i.action = :action " +
                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
            if(title!=null){
                sql.append(" AND i.title=:title");
            }
            Query query = createQuery(context,sql.toString());
            if(title!=null){
                query.setParameter("title", title);
            }
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFMonth());
            query.setParameter("endDate", DateUtils.getEndDateOFMonth());
            query.setMaxResults(top);
            return query.getResultList();
        }else if(datetype==2){
            StringBuffer sql =new StringBuffer("SELECT DISTINCT g.country " +
                    "FROM Event i " +
                    "LEFT JOIN i.geolocationeventid g " +
                    "WHERE i.action = :action " +
                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
            if(title!=null){
                sql.append(" AND i.title=:title");
            }
            Query query = createQuery(context,sql.toString());
            if(title!=null){
                query.setParameter("title", title);
            }
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFYears());
            query.setParameter("endDate", DateUtils.getEndDateOFYears());
            query.setMaxResults(top);
            return query.getResultList();
        }else{
            StringBuffer sql =new StringBuffer("SELECT DISTINCT g.country " +
                    "FROM Event i " +
                    "LEFT JOIN i.geolocationeventid g " +
                    "WHERE i.action = :action ");
            if(title!=null){
                sql.append(" AND i.title=:title");
            }
            Query query = createQuery(context,sql.toString());
            if(title!=null){
                query.setParameter("title", title);
            }
            query.setParameter("action", action);
            query.setMaxResults(top);
            return query.getResultList();
        }
    }

    @Override
    public List<Object[]> getTopViewItemCountByCountryName(Context context, Integer action, Integer datetype, Integer top,String countryname,String type,UUID collectionorcomunityid) throws SQLException {
        try {
            if (type!=null&&type.equalsIgnoreCase("collection")){
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  g.country=:countryname AND action=:action " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  g.country=:countryname AND action=:action " +
                                    "AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  g.country=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  g.country=:countryname " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                }
            }else if(type!=null&&type.equalsIgnoreCase("community")){
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and g.country=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and g.country=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and g.country=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and g.country=:countryname " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                }
            }else {
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE g.country=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE g.country=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE g.country=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE g.country=:countryname " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("action", action);
                    query.setParameter("countryname", countryname);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Object[]> getTopTrandingViewItemCountByItemid(Context context, Integer action, Integer datetype, Integer top, UUID itemid, String type, UUID collectionorcomunityid) throws SQLException {
        try {
            if (type!=null&&type.equalsIgnoreCase("collection")){
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencollection.id=:parencollection and  i.dspaceobjectid=:countryname " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencollection", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                }
            }else if(type!=null&&type.equalsIgnoreCase("community")){
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.parencommunity.id=:parencommunity and i.dspaceobjectid=:countryname " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setParameter("parencommunity", collectionorcomunityid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                }
            }else {
                if (datetype == 0) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                    query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 1) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                    query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else if (datetype == 2) {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.dspaceobjectid=:countryname AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("startDate", DateUtils.getStartDateOFYears());
                    query.setParameter("endDate", DateUtils.getEndDateOFYears());
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                } else {
                    Query query = createQuery(context,
                            "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                                    "left join i.geolocationeventid as g " +
                                    "WHERE i.dspaceobjectid=:countryname " +
                                    "GROUP BY i.actiondate ORDER BY action_count DESC");
                    query.setParameter("action", action);
                    query.setParameter("countryname", itemid);
                    query.setMaxResults(top);
                    return (List<Object[]>) query.getResultList();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Object[]> getTopViewItemCountByItemid(Context context, Integer action, Integer datetype, Integer top,UUID dspaceobjectid) throws SQLException {
        if (datetype == 0) {
            Query query = createQuery(context,
                    "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                            "left join i.geolocationeventid as g " +
                            "WHERE i.dspaceobjectid=:dspaceobjectid AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                            "GROUP BY i.actiondate ORDER BY action_count DESC");
            query.setParameter("startDate", DateUtils.getStartDateOFWeek());
            query.setParameter("endDate", DateUtils.getEndDateOFWeek());
            query.setParameter("action", action);
            query.setParameter("dspaceobjectid", dspaceobjectid);
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();
        }else if(datetype==1){
            Query query = createQuery(context,
                    "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                            "left join i.geolocationeventid as g " +
                            "WHERE i.dspaceobjectid=:dspaceobjectid AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                            "GROUP BY i.actiondate ORDER BY action_count DESC");
            query.setParameter("startDate", DateUtils.getStartDateOFMonth());
            query.setParameter("endDate", DateUtils.getEndDateOFMonth());
            query.setParameter("action", action);
            query.setParameter("dspaceobjectid", dspaceobjectid);
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();

        }else if(datetype==2){
            Query query = createQuery(context,
                    "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                            "left join i.geolocationeventid as g " +
                            "WHERE i.dspaceobjectid=:dspaceobjectid AND action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate " +
                            "GROUP BY i.actiondate ORDER BY action_count DESC");
            query.setParameter("startDate", DateUtils.getStartDateOFYears());
            query.setParameter("endDate", DateUtils.getEndDateOFYears());
            query.setParameter("action", action);
            query.setParameter("dspaceobjectid", dspaceobjectid);
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();

        }else{
            Query query = createQuery(context,
                    "select DISTINCT i.actiondate,count(i) as action_count from Event i  " +
                            "left join i.geolocationeventid as g " +
                            "WHERE i.dspaceobjectid=:dspaceobjectid AND action=:action " +
                            "GROUP BY i.actiondate ORDER BY action_count DESC");
            query.setParameter("action", action);
            query.setParameter("dspaceobjectid", dspaceobjectid);
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();

        }
    }

    @Override
    public List<Object[]> getTopViewItemCountByItem(Context context, Integer action, Integer datetype, Integer top, UUID dspaceobjectid, String type, UUID collectionorcomunityid) throws SQLException {
        try {
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT  TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i  WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n");
                if (dspaceobjectid != null) {
                    sql.append(" and i.dspaceobjectid='"+dspaceobjectid+"'\n");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD') ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT  TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i  WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (dspaceobjectid != null) {
                    sql.append(" and i.dspaceobjectid='"+dspaceobjectid+"'\n");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD') ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();


            }else  if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT  TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i  WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (dspaceobjectid != null) {
                    sql.append(" and i.dspaceobjectid='"+dspaceobjectid+"'\n");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD') ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();


            }else{
                StringBuffer sql = new StringBuffer("SELECT  TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i  WHERE   i.action ='" + action + "' \n");
                if (dspaceobjectid != null) {
                    sql.append(" and i.dspaceobjectid='"+dspaceobjectid+"'\n");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD') ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Object[]> getTopViewandserchCountByCountryName(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {

        if (type!=null&&type.equalsIgnoreCase("collection")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencollection",collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("community")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencommunity",collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4) " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else {
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.city," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4) " +
                                "GROUP BY g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getMostViewBarchartByCountry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {

        if (type!=null&&type.equalsIgnoreCase("collection")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country " +
                                "ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencollection",collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count, " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country, " +
                                "ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencollection", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country " +
                                "ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencollection", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country " +
                                "ORDER BY view_count DESC"
                );
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("community")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country " +
                                " ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencommunity",collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country " +
                                " ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencommunity", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country " +
                                " ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencommunity", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country " +
                                " ORDER BY view_count DESC"
                );
                query.setParameter("parencommunity", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }
        }else {
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country " +
                                " ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country " +
                                "ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country " +
                                "ORDER BY view_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country " +
                                "ORDER BY view_count DESC"
                );
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getMostViewBarchart(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {

        if (type!=null&&type.equalsIgnoreCase("collection")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencollection",collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencollection", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencollection", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("community")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country,g.city" +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencommunity",collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencommunity", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencommunity", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("parencommunity", collectionorcomunityid);
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }
        }else {
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +"GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city " +
                                "ORDER BY total_count DESC"
                );
                if(top!=null) {
                    query.setMaxResults(top);
                }
                return (List<Object[]>) query.getResultList();
            }
        }
    }



    @Override
    public List<Object[]> getTopViewandserchCountByCountryMap(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {

        if (type!=null&&type.equalsIgnoreCase("collection")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencollection",collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("community")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencommunity",collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }

        }else if(type!=null&&type.equalsIgnoreCase("item")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.dspaceobjectid=:dspaceobjectid and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("dspaceobjectid",collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.dspaceobjectid=:dspaceobjectid and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("dspaceobjectid", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.dspaceobjectid=:dspaceobjectid and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("dspaceobjectid", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.dspaceobjectid=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else {
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }

    }

    @Override
    public List<Object[]> getTopViewandserchCountByCountryMapcountry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid,String country) throws SQLException {

        if (type!=null&&type.equalsIgnoreCase("collection")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencollection",collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("community")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencommunity",collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else {
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.action IN (256, 1024, 4096) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.action IN (256, 1024, 4) " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >=:startDate " +
                                "AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country And e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setMaxResults(top);
                query.setParameter("country",country);
                return (List<Object[]>) query.getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTopViewByCommunity(Context context, Integer action, Integer datetype, Integer top, String type) throws SQLException {
        if(datetype==0) {
            Query query = createQuery(context,
                    "select DISTINCT g.country,i.parencommunity.id,count(i) as action_count from Event i " +
                            "left join i.geolocationeventid as g " +
                            "WHERE action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate  " +
                            "GROUP BY i.parencommunity.id,g.country ORDER BY action_count DESC");
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFWeek());
            query.setParameter("endDate", DateUtils.getEndDateOFWeek());
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();
        }else if(datetype==1){
            Query query = createQuery(context,
                    "select DISTINCT g.country,i.parencommunity.id,count(i) as action_count from Event i " +
                            "left join i.geolocationeventid as g " +
                            "WHERE action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate  " +
                            "GROUP BY i.parencommunity.id,g.country ORDER BY action_count DESC");
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFMonth());
            query.setParameter("endDate", DateUtils.getEndDateOFMonth());
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();
        }else if(datetype==2){
            Query query = createQuery(context,
                    "select DISTINCT g.country,i.parencommunity.id,count(i) as action_count from Event i " +
                            "left join i.geolocationeventid as g " +
                            "WHERE action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate  " +
                            "GROUP BY i.parencommunity.id,g.country ORDER BY action_count DESC");
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFYears());
            query.setParameter("endDate", DateUtils.getEndDateOFYears());
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();
        }else{
            Query query = createQuery(context,
                    "select DISTINCT g.country,i.parencommunity.id,count(i) as action_count from Event i " +
                            "left join i.geolocationeventid as g " +
                            "WHERE action=:action " +
                            "GROUP BY i.parencommunity.id,g.country ORDER BY action_count DESC");
            query.setParameter("action", action);
            query.setMaxResults(top);
            return (List<Object[]>) query.getResultList();
        }
    }
    @Override
    public List<Object[]> getItemAnalytics(Context context, Integer action, Integer datetype, Integer top, String type, UUID itemid) throws SQLException {

        if(datetype==0) {
            StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,   \n" +
                    "    SUM(CASE WHEN i.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                    "    SUM(CASE WHEN i.action = 4096 THEN 1 ELSE 0 END) AS bitsream_count\n" +
                    "FROM Event AS i\n" +
                    "where  i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                    "AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                    "and i.dspaceobjectid='" + itemid + "'\n" +
                    "GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                    "ORDER BY view_count DESC, bitsream_count DESC,action_date ASC\n" +
                    "LIMIT '" + top + "';");
            return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
        }else  if(datetype==1){
            StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,   \n" +
                    "    SUM(CASE WHEN i.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                    "    SUM(CASE WHEN i.action = 4096 THEN 1 ELSE 0 END) AS bitsream_count\n" +
                    "FROM Event AS i\n" +
                    "where  i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                    "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                    "and i.dspaceobjectid='" + itemid + "'\n" +
                    "GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                    "ORDER BY view_count DESC, bitsream_count DESC,action_date ASC\n" +
                    "LIMIT '" + top + "';");
            return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

        }else if(datetype==2){
            StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,   \n" +
                    "    SUM(CASE WHEN i.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                    "    SUM(CASE WHEN i.action = 4096 THEN 1 ELSE 0 END) AS bitsream_count\n" +
                    "FROM Event AS i\n" +
                    "where  i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                    "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                    "and i.dspaceobjectid='" + itemid + "'\n" +
                    "GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                    "ORDER BY view_count DESC, bitsream_count DESC,action_date ASC\n" +
                    "LIMIT '" + top + "';");
            return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

        }else{
            StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,   \n" +
                    "    SUM(CASE WHEN i.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                    "    SUM(CASE WHEN i.action = 4096 THEN 1 ELSE 0 END) AS bitsream_count\n" +
                    "FROM Event AS i\n" +
                    "where i.dspaceobjectid='" + itemid + "'\n" +
                    "GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                    "ORDER BY view_count DESC, bitsream_count DESC,action_date ASC\n" +
                    "LIMIT '" + top + "';");
            return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
        }
    }
    @Override
    public List<Object[]> getTrendingSearches(Context context, Integer action, Integer datetype, Integer top, String type,UUID collectionorcomunityid) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if(datetype==0) {
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        "  AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        "  AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==2){
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        "  AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else{
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if(datetype==0) {
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        "  AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        "  AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==2){
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        "  AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else{
                StringBuffer sql=new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='"+action+"' \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '"+top+"'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
        else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='" + action + "' \n" +
                        "  AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='" + action + "' \n" +
                        "  AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '" + top + "'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='" + action + "' \n" +
                        "  AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '" + top + "'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT i.title,count(*) as action_count  \n" +
                        " FROM Event i \n" +
                        "  WHERE   i.action ='" + action + "' \n" +
                        " GROUP BY i.title ORDER BY action_count desc limit '" + top + "'");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTrendingCommunity(Context context, Integer action, Integer datetype, Integer top, String type,UUID collectionorcomunityid,MetadataField metadataField) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null){
            if(datetype==0) {
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==2){
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else{
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else  if(type!=null&&type.equalsIgnoreCase("collection")){

            if(datetype==0) {
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==2){
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else{
                StringBuffer sql=new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '"+top+"';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    GROUP BY mv.text_value\n" +
                        "                    ORDER BY action_count desc limit '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTrendingSearcheLineChart(Context context, Integer action, Integer datetype, Integer top, String type,UUID collectionorcomunityid,String title) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='"+action+"' \n" +
                        " AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n"+
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ="+action+" \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ="+action+" \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ="+action+"  AND i.parencommunity = '"+collectionorcomunityid+"'");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='"+action+"' \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ="+action+" \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ="+action+" \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        " AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ="+action+" AND i.parencollection = '"+collectionorcomunityid+"'");
                if(title!=null) {
                    sql.append(" AND i.title='"+title+"'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action =" + action + " \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action =" + action + " \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action =" + action + " \n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTrendingSearcheMap(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid,String title) throws SQLException {

        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        "AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        "AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        "AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT gi.city,gi.lat,gi.lon, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.city,gi.lat,gi.lon;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTrandingCommunityMap(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String title,MetadataField metadataField) throws SQLException {

        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n"+
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n"+
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n"+
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT  gi.city,gi.lat,gi.lon,COUNT(i) AS action_count,gi.country\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.city,gi.lat,gi.lon,gi.country order by action_count;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTrandingCommunityMapArea(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String title,MetadataField metadataField) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencommunity = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null)
        {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencollection = '" + collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }

        }else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT  gi.country,COUNT(i) AS action_count\n" +
                        " FROM Event i \n" +
                        " left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        " LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        " LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" and mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTrandingserchMapArea(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String title) throws SQLException {

        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT gi.country,COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else {
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT gi.country,COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }else {
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT gi.country,COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        "AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        "AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n" +
                        "AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT gi.country, COUNT(i) AS action_count  \n" +
                        "FROM Event i left join geolocationevent as gi on gi.uuid = i.geolocationeventid\n" +
                        "WHERE   i.action =" + action + "\n");
                if (title != null) {
                    sql.append(" AND i.title='" + title + "'\n");
                }
                sql.append(" GROUP BY gi.country;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<String> getCountries(Context context,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException {
//        Query query = createQuery(context,
//                "SELECT DISTINCT g.country " +
//                        "FROM Event i " +
//                        "LEFT JOIN i.geolocationeventid g " +
//                        "WHERE i.action  in (256,1024,3) " +
//                        "ORDER BY g.country ASC");
//        query.setMaxResults(top);

        if(datetype==0) {
            StringBuffer sql = new StringBuffer("SELECT DISTINCT g.country\n" +
                    "                        FROM Event i\n" +
                    "                        LEFT JOIN geolocationevent as g on i.geolocationeventid=g.uuid\n" +
                    "                        WHERE i.action  in (256,1024,4096)\n" +
                    " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "' \n" +
                    "                        AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                    " and g.country is not null\n" +
                    "                        ORDER BY g.country ASC");

            return createSQLQuery(context, sql.toString()).list();
        }else if(datetype==1){
            StringBuffer sql = new StringBuffer("SELECT DISTINCT g.country\n" +
                    "                        FROM Event i\n" +
                    "                        LEFT JOIN geolocationevent as g on i.geolocationeventid=g.uuid\n" +
                    "                        WHERE i.action  in (256,1024,4096)\n" +
                    " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "' \n" +
                    "                        AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                    " and g.country is not null\n" +
                    "                        ORDER BY g.country ASC");

            return createSQLQuery(context, sql.toString()).list();
        }else if(datetype==2){
            StringBuffer sql = new StringBuffer("SELECT DISTINCT g.country\n" +
                    "                        FROM Event i\n" +
                    "                        LEFT JOIN geolocationevent as g on i.geolocationeventid=g.uuid\n" +
                    "                        WHERE i.action  in (256,1024,4096)\n" +
                    " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "' \n" +
                    "                        AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                    " and g.country is not null\n" +
                    "                        ORDER BY g.country ASC");

            return createSQLQuery(context, sql.toString()).list();
        }else{
            StringBuffer sql = new StringBuffer("SELECT DISTINCT g.country\n" +
                    "                        FROM Event i\n" +
                    "                        LEFT JOIN geolocationevent as g on i.geolocationeventid=g.uuid\n" +
                    "                        WHERE i.action  in (256,1024,4096)\n" +
                    " and g.country is not null\n" +
                    "                        ORDER BY g.country ASC");

            return createSQLQuery(context, sql.toString()).list();
        }
    }


    @Override
    public List<Object[]> getTrendingTypes(Context context,Integer top,Integer datetype,String type,UUID collectioncommunity,MetadataField metadataField) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectioncommunity!=null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencommunity = '"+collectioncommunity+"'\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencommunity = '"+collectioncommunity+"'\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencommunity = '"+collectioncommunity+"'\n" +

                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencommunity = '"+collectioncommunity+"'\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectioncommunity!=null){
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencollection = '"+collectioncommunity+"'\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencollection = '"+collectioncommunity+"'\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencollection = '"+collectioncommunity+"'\n" +

                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    AND i.parencollection = '"+collectioncommunity+"'\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
        else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value ,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value\n" +
                        "                    ORDER BY mv.text_value ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }

    }

    @Override
    public List<String> getTrendingTypesDaterange(Context context, Integer top, Integer datetype,String type,UUID collectionorcomunityid,MetadataField metadataField) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            }
        }else {


            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT   mv.text_value\n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "            GROUP BY mv.text_value");

                return createSQLQuery(context, sql.toString()).list();
            }
        }
    }

    @Override
    public List<UUID> getTrendingTypes(Context context,Integer action, Integer datetype, Integer top,MetadataField metadataField) throws SQLException {
        if(datetype==0) {
            Query query = createQuery(context,
                    "SELECT DISTINCT i.dspaceobjectid " +
                            "FROM Event i " +
                            "WHERE i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFWeek());
            query.setParameter("endDate", DateUtils.getEndDateOFWeek());
            query.setMaxResults(top);
            return query.getResultList();
        }else if(datetype==1){
            Query query = createQuery(context,
                    "SELECT DISTINCT i.dspaceobjectid " +
                            "FROM Event i " +
                            "WHERE i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFMonth());
            query.setParameter("endDate", DateUtils.getEndDateOFMonth());
            query.setMaxResults(top);
            return query.getResultList();
        }else if(datetype==2){
            Query query = createQuery(context,
                    "SELECT DISTINCT i.dspaceobjectid " +
                            "FROM Event i " +
                            "WHERE i.action=:action AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(i.actiondate, 'YYYY-MM-DD') <= :endDate");
            query.setParameter("action", action);
            query.setParameter("startDate", DateUtils.getStartDateOFYears());
            query.setParameter("endDate", DateUtils.getEndDateOFYears());
            query.setMaxResults(top);
            return query.getResultList();
        }else {
            Query query = createQuery(context,
                    "SELECT DISTINCT i.dspaceobjectid " +
                            "FROM Event i " +
                            "WHERE i.action=:action");
            query.setParameter("action", action);
            query.setMaxResults(top);
            return query.getResultList();
        }
    }

    @Override
    public List<Object[]> getTrendingTypesLineChart(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String Trandingtype,MetadataField metadataField) throws SQLException {

        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"' " +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id ="+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"' " +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"' " +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else{
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id ="+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"' " +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"' " +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"' " +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }else{
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='"+action+"' "+
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if(Trandingtype!=null){
                    sql.append(" AND mv.text_value='"+Trandingtype+"'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' " +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "' " +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (Trandingtype != null) {
                    sql.append(" AND mv.text_value='" + Trandingtype + "'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' " +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "' " +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (Trandingtype != null) {
                    sql.append(" AND mv.text_value='" + Trandingtype + "'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' " +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "' " +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (Trandingtype != null) {
                    sql.append(" AND mv.text_value='" + Trandingtype + "'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,\n" +
                        "\t\t\t\tCOUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' " +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (Trandingtype != null) {
                    sql.append(" AND mv.text_value='" + Trandingtype + "'");
                }
                sql.append(" GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        "                    ORDER BY action_date ASC;");

                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
    }

    @Override
    public List<Object[]> getTrendingTypeExeleData(Context context, Integer action, Integer datetype, String type, UUID collectionorcomunityid, MetadataField metadataField) throws SQLException {
        if (type != null && type.equalsIgnoreCase("community") && collectionorcomunityid != null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "AND i.parencommunity = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE   i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "AND i.parencommunity = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE  i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "AND i.parencommunity = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +

                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE   i.action =256\n" +
                        "AND i.parencommunity = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        } else if (type != null && type.equalsIgnoreCase("collection") && collectionorcomunityid != null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +

                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE   i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "AND i.parencollection = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "AND i.parencollection = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();


            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "AND i.parencollection = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");


            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE   i.parencollection = '" + collectionorcomunityid + "'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append("AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            }
        } else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE   i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE  i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +

                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE  i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n");

                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" AND mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT mv.text_value,\n" +
                        "sum(case when i.action=256 then 1 else 0 end) as viewcount, \n" +
                        "sum(case when i.action=4096 then 1 else 0 end) as download  \n" +
                        "FROM Event i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE ");
                if (metadataField != null && metadataField.getID() != null) {
                    sql.append(" mv.metadata_field_id = '" + metadataField.getID() + "' \n");
                }
                sql.append("GROUP BY mv.text_value order by viewcount desc;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }

        }
        return null;
    }

    @Override
    public List<Object[]> getTrendingCommunityLineChart(Context context, Integer action, Integer datetype, Integer top, String type,String title,UUID collectionorcomunityid,MetadataField metadataField) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND i.parencommunity ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND i.parencommunity ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND i.parencommunity ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.parencommunity ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }

        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND i.parencollection ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND i.parencollection ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND i.parencollection ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN Item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.parencollection ='"+collectionorcomunityid+"'" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }
        else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT DISTINCT TO_CHAR(i.action_date, 'YYYY-MM-DD') AS action_date,COUNT(i) AS action_count  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"\n");
                if (title != null) {
                    sql.append(" AND mv.text_value='" + title + "'\n");
                }
                sql.append("GROUP BY TO_CHAR(i.action_date, 'YYYY-MM-DD')\n" +
                        " ORDER BY action_date ASC;");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        }

    }

    @Override
    public int getTrendingTypesTotalhint(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String trendingTypes,MetadataField metadataField) throws SQLException {

        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() +"'\n" +
                        "                    AND i.action_date <= ' "+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() +"'\n" +
                        "                    AND i.action_date <= ' "+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+" ");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() +"'\n" +
                        "                    AND i.action_date <= ' "+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }else{
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }


        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() +"'\n" +
                        "                    AND i.action_date <= ' "+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() +"'\n" +
                        "                    AND i.action_date <= ' "+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() +"'\n" +
                        "                    AND i.action_date <= ' "+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }else{
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }
        }
        else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND i.action_date <= ' " + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND i.action_date <= ' " + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= ' " + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            } else {
                StringBuffer sql = new StringBuffer("SELECT count(*)  \n" +
                        "                    FROM Event i \n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE   i.action =256 \n" +
                        "                    AND mv.metadata_field_id = "+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }
        }
    }

    @Override
    public int getHintByAction(Context context, Integer action, Integer datetype,String type,UUID collectionorcomunityid,String title) throws SQLException {

        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFWeek() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFMonth() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFYears() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        "");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFWeek() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFMonth() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFYears() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        "");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }
        }else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFWeek() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFMonth() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        " AND i.action_date <= ' " + DateUtils.getEndDateOFYears() + " 23:23:59'");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else {
                StringBuffer sql = new StringBuffer("SELECT count(*) \n" +
                        " FROM Event i \n" +
                        " WHERE   i.action ='" + action + "' \n");
                if (title != null) {
                    sql.append(" AND i.title = '" + title + "'");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }
        }
    }

    @Override
    public int getTrendingCommunityhint(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String trendingTypes,MetadataField metadataField) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +

                        "                    WHERE i.action ='"+action+"'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +

                        "                    WHERE i.action ='"+action+"'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +

                        "                    WHERE i.action ='"+action+"'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }else{
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN collection AS it ON i.parencollection = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +

                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"\n" +
                        "                    WHERE i.action ='"+action+"'\n" );

                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if(datetype==0) {
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE i.action ='"+action+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " AND i.action_date >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }else if(datetype==1){
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE i.action ='"+action+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " AND i.action_date >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }else if(datetype==2){
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE i.action ='"+action+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " AND i.action_date >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        "                    AND i.action_date <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }else{
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n" +
                        " AND mv.metadata_field_id = "+metadataField.getID()+"\n" +
                        "                    WHERE i.action ='"+action+"'\n" );

                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='"+trendingTypes+"';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            }
        }else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE i.action ='" + action + "'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"\n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='" + trendingTypes + "';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE i.action ='" + action + "'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"\n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        " AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='" + trendingTypes + "';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE i.action ='" + action + "'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"\n" +
                        " AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='" + trendingTypes + "';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());
            } else {
                StringBuffer sql = new StringBuffer("SELECT  count(*) FROM Event i\n" +
                        "                    LEFT JOIN community AS it ON i.parencommunity = it.uuid\n" +
                        "                    LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "                    WHERE i.action ='" + action + "'\n" +
                        " AND mv.metadata_field_id ="+metadataField.getID()+"");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value='" + trendingTypes + "';");
                }
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }
        }


    }

    @Override
    public List<Object[]> getTrendingTypesData(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid,String trendingTypes,MetadataField metadataField) throws SQLException {
        if (type != null && type.equalsIgnoreCase("collection")) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value \n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n" +
                        "  AND i.parencollection = '" + collectionorcomunityid + "'\n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append(" AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + "'\n" +
                        "GROUP BY  i.title,idspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n" +
                        "  AND i.parencollection = '" + collectionorcomunityid + "' \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append(" AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + "'\n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT i.title, COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n" +
                        "  AND i.parencollection = '" + collectionorcomunityid + "' \n");

                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFYears() + "'\n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT  i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n" +
                        "  AND mv.text_value = '" + trendingTypes + "' \n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        } else if (type != null && type.equalsIgnoreCase("community")) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT i.title, COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n" +
                        "  AND i.parencommunity = '" + collectionorcomunityid + "' \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + "'\n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT i.title, COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n" +
                        "  AND i.parencommunity = '" + collectionorcomunityid + "' \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("  AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + "'\n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT i.title, COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append(" AND i.parencommunity = '" + collectionorcomunityid + "' \n" +
                        "  AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFYears() + "'\n" +
                        "GROUP BY i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            } else {
                StringBuffer sql = new StringBuffer("SELECT i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n" +
                        "  AND i.parencommunity = '" + collectionorcomunityid + "' \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT '" + top + "';");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();
            }
        } else {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("AND i.action_date >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT " + top + ";");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList();

            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("AND i.action_date >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT " + top + ";");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList(); }
            else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("AND i.action_date >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "  AND i.action_date <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        "GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT " + top + ";");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList(); }
            else {
                StringBuffer sql = new StringBuffer("SELECT i.title,COUNT(i.dspaceobjectid) as counts, CAST(i.dspaceobjectid AS TEXT) AS dspaceobjectid,mv.text_value\n" +
                        "FROM event AS i\n" +
                        "LEFT JOIN item AS it ON i.dspaceobjectid = it.uuid\n" +
                        "LEFT JOIN metadatavalue AS mv ON it.uuid = mv.dspace_object_id\n" +
                        "WHERE i.action = 256 \n" +
                        "  AND mv.metadata_field_id = "+metadataField.getID()+" \n");
                if (trendingTypes != null) {
                    sql.append(" AND mv.text_value = '" + trendingTypes + "' \n");
                }
                sql.append("GROUP BY  i.title,i.dspaceobjectid,mv.text_value order by counts desc\n" +
                        "LIMIT " + top + ";");
                return (List<Object[]>) createSQLQuery(context, sql.toString()).getResultList(); }
        }
    }


    @Override
    public List<Object[]> getTopViewandserchCountByCountry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String country) throws SQLException {

        if (type!=null&&type.equalsIgnoreCase("collection")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencollection",collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencollection.id=:parencollection and e.action IN (256, 1024, 4) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencollection", collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencollection.id=:parencollection and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("country",country);
                query.setParameter("parencollection",collectionorcomunityid);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else if(type!=null&&type.equalsIgnoreCase("community")){
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("parencommunity",collectionorcomunityid);
                query.setParameter("country",country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setParameter("country", country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setParameter("country", country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.parencommunity.id=:parencommunity and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("parencommunity", collectionorcomunityid);
                query.setParameter("country", country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }else {
            if (datetype == 0) {
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFWeek());
                query.setParameter("endDate", DateUtils.getEndDateOFWeek());
                query.setParameter("country", country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==1){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFMonth());
                query.setParameter("endDate", DateUtils.getEndDateOFMonth());
                query.setParameter("country", country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else if(datetype==2){
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.action IN (256, 1024, 4096) AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') >= :startDate AND TO_CHAR(e.actiondate, 'YYYY-MM-DD') <= :endDate " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("startDate", DateUtils.getStartDateOFYears());
                query.setParameter("endDate", DateUtils.getEndDateOFYears());
                query.setParameter("country", country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }else{
                Query query = createQuery(context,
                        "SELECT DISTINCT g.country," +
                                "SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count," +
                                "SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count," +
                                "SUM(CASE WHEN e.action = 1024 THEN 1 ELSE 0 END) AS search_count," +
                                "COUNT(e) AS total_count,g.city,g.lat,g.lon " +
                                "FROM Event e " +
                                "LEFT JOIN e.geolocationeventid g " +
                                "WHERE g.country=:country and e.action IN (256, 1024, 4096) " +
                                "GROUP BY g.country,g.city,g.lat,g.lon " +
                                "ORDER BY total_count DESC"
                );
                query.setParameter("country", country);
                query.setMaxResults(top);
                return (List<Object[]>) query.getResultList();
            }
        }

    }

    @Override
    public int getTotalViewCountByItemid(Context context, UUID itemid,Integer action,String type,UUID collectionorcomunityid) throws SQLException {
        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {
            Query query = createQuery(context,
                    "select count(i) from Event i  " +
                            "WHERE i.dspaceobjectid=:dspaceobjectid and i.action=:action and i.parencommunity.id=:parencommunity");
            query.setParameter("dspaceobjectid", itemid);
            query.setParameter("parencommunity", collectionorcomunityid);
            query.setParameter("action", action);
            return count(query);
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            Query query = createQuery(context,
                    "select count(i) from Event i  " +
                            "WHERE i.dspaceobjectid=:dspaceobjectid and i.action=:action and i.parencollection.id=:parencollection");
            query.setParameter("dspaceobjectid", itemid);
            query.setParameter("parencollection", collectionorcomunityid);
            query.setParameter("action", action);
            return count(query);
        }else {
            Query query = createQuery(context,
                    "select count(i) from Event i  " +
                            "WHERE i.dspaceobjectid=:dspaceobjectid and i.action=:action");
            query.setParameter("dspaceobjectid", itemid);
            query.setParameter("action", action);
            return count(query);
        }
    }

    @Override
    public int getTotalViewCountByActionandItemandDateType(Context context, UUID itemid, Integer action,Integer datetype,String type,UUID collectionorcomunityid) throws SQLException {

        if(type!=null&&type.equalsIgnoreCase("community") && collectionorcomunityid!=null) {

            if(datetype==0) {
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            }else if(datetype==1){
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            } else if (datetype==2) {
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            }else {
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        " AND i.parencommunity = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }
        }else if(type!=null&&type.equalsIgnoreCase("collection") && collectionorcomunityid!=null){
            if(datetype==0) {
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '"+DateUtils.getStartDateOFWeek()+"'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '"+DateUtils.getEndDateOFWeek()+" 23:23:59'\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            }else if(datetype==1){
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '"+DateUtils.getStartDateOFMonth()+"'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '"+DateUtils.getEndDateOFMonth()+" 23:23:59'\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            } else if (datetype==2) {
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '"+DateUtils.getStartDateOFYears()+"'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '"+DateUtils.getEndDateOFYears()+" 23:23:59'\n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            }else {
                StringBuffer sql=new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='"+action+"' \n" +
                        " AND i.parencollection = '"+collectionorcomunityid+"'\n"+
                        " and i.dspaceobjectid='"+itemid+"'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }
        }else {

            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '" + DateUtils.getStartDateOFWeek() + "'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '" + DateUtils.getEndDateOFWeek() + " 23:23:59'\n" +
                        " and i.dspaceobjectid='" + itemid + "'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '" + DateUtils.getStartDateOFMonth() + "'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '" + DateUtils.getEndDateOFMonth() + " 23:23:59'\n" +
                        " and i.dspaceobjectid='" + itemid + "'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        "                     AND TO_CHAR(i.action_date, 'YYYY-MM-DD') >= '" + DateUtils.getStartDateOFYears() + "'\n" +
                        "                    AND TO_CHAR(i.action_date, 'YYYY-MM-DD') <= '" + DateUtils.getEndDateOFYears() + " 23:23:59'\n" +
                        " and i.dspaceobjectid='" + itemid + "'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());


            } else {
                StringBuffer sql = new StringBuffer("SELECT count(*)  as counts\n" +
                        "                    FROM Event i \n" +
                        "                    WHERE   i.action ='" + action + "' \n" +
                        " and i.dspaceobjectid='" + itemid + "'");
                return Integer.parseInt(createSQLQuery(context, sql.toString()).uniqueResult().toString());

            }
        }
    }

    @Override
    public List<Object[]> findAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user, Integer action) throws SQLException {
        return findAllByCurrentDate(context, limit, offset, startDate, endDate, user, action, null, null, null);
    }

    @Override
    public List<Object[]> findAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user, Integer action, String usertype, String schoolname, String province) throws SQLException {
        // Building the SQL query
        StringBuilder queryStringBuilder = new StringBuilder("select  CAST(e.uuid AS VARCHAR) AS uuid,\n" +
                "e.title,\n" +
                "TO_CHAR(e.action_date, 'YYYY-MM-DD hh:mm:ss') AS action_date,\n" +
                "e.action,\n" +
                "e.dspaceobjecttype,\n" +
                "CAST(e.userid AS VARCHAR) AS userid,\n" +
                "CAST(e.dspaceobjectid AS VARCHAR) AS dspaceobjectid,\n" +
                "e.schoolname,\n" +
                "e.province\n" +
                "from public.event e where 1=1 ");
        if (startDate != null && endDate != null) {
            queryStringBuilder.append(" and (e.action_date between '"+startDate+"' and '"+endDate+" 23:23:59') ");
        }else {
            System.out.println("startDate or endDate is null, using default date range for the current week.");
        }
        if (user != null&&user.getID()!=null) {
            queryStringBuilder.append("and e.userid='"+user.getID()+"'");
        }
        if(action!=null) {
            queryStringBuilder.append("and  e.action ='"+action+"'");
        }
        if (usertype != null && !usertype.trim().isEmpty()) {
            queryStringBuilder.append(" and e.usertype = '"+usertype+"'");
        }
        if (schoolname != null && !schoolname.trim().isEmpty()) {
            queryStringBuilder.append(" and e.schoolname = '"+schoolname+"'");
        }
        if (province != null && !province.trim().isEmpty()) {
            queryStringBuilder.append(" and e.province = '"+province+"'");
        }
        queryStringBuilder.append(" ORDER BY e.action_date DESC");
        if(offset!=null && limit!=null){
            queryStringBuilder.append(" offset "+offset+" limit "+limit+"");
        }
        System.out.println("sql ::"+queryStringBuilder.toString());
        return (List<Object[]>) createSQLQuery(context, queryStringBuilder.toString()).getResultList();
    }



    @Override
    public int countfindAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user,Integer action) throws SQLException {
        return countfindAllByCurrentDate(context, limit, offset, startDate, endDate, user, action, null, null, null);
    }

    @Override
    public int countfindAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user,Integer action, String usertype, String schoolname, String province) throws SQLException {
        StringBuilder queryStringBuilder = new StringBuilder("select count(*) from public.event e where 1=1 ");
        if (startDate != null && endDate != null) {
            queryStringBuilder.append(" and (e.action_date between '"+startDate+"' and '"+endDate+" 23:23:59') ");
        }
        if (user != null&&user.getID()!=null) {
            queryStringBuilder.append("and e.userid='"+user.getID()+"'");
        }
        if(action!=null) {
            queryStringBuilder.append("and  e.action ='"+action+"'");
        }
        if (usertype != null && !usertype.trim().isEmpty()) {
            queryStringBuilder.append(" and e.usertype = '"+usertype+"'");
        }
        if (schoolname != null && !schoolname.trim().isEmpty()) {
            queryStringBuilder.append(" and e.schoolname = '"+schoolname+"'");
        }
        if (province != null && !province.trim().isEmpty()) {
            queryStringBuilder.append(" and e.province = '"+province+"'");
        }
        System.out.println("sql count:::"+queryStringBuilder.toString());
        return Integer.parseInt(createSQLQuery(context, queryStringBuilder.toString()).uniqueResult().toString());
    }

    @Override
    public Event getEventById(Context context, UUID uuid) {
        try {
            Query query = createQuery(context, "SELECT e from  Event as e where e.id =:uuid");
            query.setParameter("uuid", uuid);
            return (Event) query.getSingleResult();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("in error " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<DSpaceObjectCountDTO> getTopMostViewBarchartContry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        if (type != null && type.equalsIgnoreCase("community") && collectionorcomunityid != null) {
            if (datetype == 0) {
                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencommunity = '" + collectionorcomunityid + "'\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFWeek());
                query.setParameter("etdate", DateUtils.getEndDateOFWeek());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            } else if (datetype == 1) {
                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencommunity = '" + collectionorcomunityid + "'\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFMonth());
                query.setParameter("etdate", DateUtils.getEndDateOFMonth());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;

            } else if (datetype == 2) {
                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencommunity = '" + collectionorcomunityid + "'\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFYears());
                query.setParameter("etdate", DateUtils.getEndDateOFYears());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            } else {
                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencommunity = '" + collectionorcomunityid + "'\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            }
        } else if (type != null && type.equalsIgnoreCase("collection") && collectionorcomunityid != null) {
            if (datetype == 0) {

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencollection = '" + collectionorcomunityid + "'\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFWeek());
                query.setParameter("etdate", DateUtils.getEndDateOFWeek());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            } else if (datetype == 1) {

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencollection = '" + collectionorcomunityid + "'\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFMonth());
                query.setParameter("etdate", DateUtils.getEndDateOFMonth());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            } else if (datetype == 2) {

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencollection = '" + collectionorcomunityid + "'\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFYears());
                query.setParameter("etdate", DateUtils.getEndDateOFYears());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            } else {

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        " AND parencollection = '" + collectionorcomunityid + "'\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);

                Query query = createSQLQuery(context, sql.toString());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            }
        } else {
            if (datetype == 0) {

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);
                System.out.println("week:::"+sql.toString());
                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFWeek());
                query.setParameter("etdate", DateUtils.getEndDateOFWeek());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly

                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            }else if(datetype==1){

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);
                // System.out.println("moth:::"+sql.toString());
                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFMonth());
                query.setParameter("etdate", DateUtils.getEndDateOFMonth());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            }else if(datetype==2){

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') >=:stdate\n" +
                        "  AND TO_CHAR(e.action_date, 'YYYY-MM-DD') <=:etdate\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);
                //System.out.println("years:::"+sql.toString());
                Query query = createSQLQuery(context, sql.toString());
                query.setParameter("stdate", DateUtils.getStartDateOFYears());
                query.setParameter("etdate", DateUtils.getEndDateOFYears());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            }else{

                StringBuffer sql = new StringBuffer("SELECT \n" +
                        "    e.dspaceobjectid,\n" +
                        "    MIN(g.country) AS country,  -- Use MIN to avoid splitting groups\n" +
                        "    SUM(CASE WHEN e.action = 256 THEN 1 ELSE 0 END) AS view_count,\n" +
                        "    SUM(CASE WHEN e.action = 4096 THEN 1 ELSE 0 END) AS download_count\n" +
                        "FROM Event e\n" +
                        "LEFT JOIN GeolocationEvent g ON e.geolocationeventid = g.uuid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 256 THEN 1 ELSE 0 END) AS total_view_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 256\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") tv ON e.dspaceobjectid = tv.dspaceobjectid\n" +
                        "LEFT JOIN (\n" +
                        "    SELECT dspaceobjectid, \n" +
                        "           SUM(CASE WHEN action = 4096 THEN 1 ELSE 0 END) AS total_download_count\n" +
                        "    FROM Event\n" +
                        "    WHERE action = 4096\n" +
                        "    GROUP BY dspaceobjectid\n" +
                        ") td ON e.dspaceobjectid = td.dspaceobjectid\n" +
                        "WHERE e.action IN (256, 4096)\n" +
                        "GROUP BY e.dspaceobjectid, tv.total_view_count, td.total_download_count\n" +
                        "ORDER BY view_count DESC\n" +
                        "LIMIT " + top);
                //System.out.println("all:::"+sql.toString());
                Query query = createSQLQuery(context, sql.toString());
                query.unwrap(org.hibernate.query.NativeQuery.class)
                        .addScalar("dspaceobjectid", StandardBasicTypes.UUID_CHAR)
                        .addScalar("country", StandardBasicTypes.STRING)
                        .addScalar("view_count", StandardBasicTypes.INTEGER)
                        .addScalar("download_count", StandardBasicTypes.INTEGER);
                // Set the expected return type explicitly
                List<Object[]> results = query.getResultList();
                List<DSpaceObjectCountDTO> dtoList = new ArrayList<>();
                for (Object[] result : results) {
                    UUID dspaceObjectId = result[0] != null ? (UUID) result[0] : null;
                    String country = result[1] != null ? (String) result[1] : "Unknown";
                    Integer view = result[2] != null ? ((Number) result[2]).intValue() : 0;
                    Integer download_count = result[3] != null ? ((Number) result[3]).intValue() : 0;
                    DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO(dspaceObjectId, country, view, download_count);
                    dtoList.add(dto);
                }
                return dtoList;
            }
        }
    }

    @Override
    public List<String> getByType(Context context, Integer type) throws SQLException {
        try {
            if (type == null) {
                return new ArrayList<>();
            }
            // type = 1 -> usertype
            // type = 2 -> schoolname (to be implemented later)
            // type = 3 -> province   (to be implemented later)
            if (type == 1) {
                Query query = createQuery(context,
                        "SELECT DISTINCT e.usertype FROM Event e " +
                        "WHERE e.usertype IS NOT NULL AND e.usertype <> '' " +
                        "ORDER BY e.usertype ASC");
                return query.getResultList();
            }else  if (type == 2) {
                Query query = createQuery(context,
                        "SELECT DISTINCT e.schoolname FROM Event e " +
                                "WHERE e.schoolname IS NOT NULL AND e.schoolname <> '' " +
                                "ORDER BY e.schoolname ASC");
                return query.getResultList();
            }else  if (type == 3) {
                Query query = createQuery(context,
                        "SELECT DISTINCT e.province FROM Event e " +
                                "WHERE e.province IS NOT NULL AND e.province <> '' " +
                                "ORDER BY e.province ASC");
                return query.getResultList();
            }

            // type 2 and 3 are not implemented yet; return an empty list until added
            return new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("in error " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Object[]> findActivityByType(Context context, String type) throws SQLException {
        return findActivityByType(context, type, null, null, null, null, null, null, null);
    }

    @Override
    public List<Object[]> findActivityByType(Context context, String type, Date startDate, Date endDate,
                                             EPerson user, Integer action, String usertype,
                                             String schoolname, String province) throws SQLException {
        StringBuilder queryStringBuilder = new StringBuilder();
        if ("schoolname".equalsIgnoreCase(type)) {
            queryStringBuilder.append("SELECT schoolname, action, COUNT(*) AS number_of_activities\n" +
                    "FROM event\n");
        } else if ("province".equalsIgnoreCase(type)) {
            queryStringBuilder.append("SELECT province, action, COUNT(*) AS number_of_activities\n" +
                    "FROM event\n");
        } else {
            return new ArrayList<>();
        }
        queryStringBuilder.append(" WHERE 1=1 ");
        if (startDate != null && endDate != null) {
            queryStringBuilder.append(" and (action_date between '" + startDate + "' and '" + endDate + " 23:23:59') ");
        }
        if (user != null && user.getID() != null) {
            queryStringBuilder.append(" and userid='" + user.getID() + "'");
        }
        if (action != null) {
            queryStringBuilder.append(" and action='" + action + "'");
        }
        if (usertype != null && !usertype.trim().isEmpty()) {
            queryStringBuilder.append(" and usertype = '" + usertype + "'");
        }
        if (schoolname != null && !schoolname.trim().isEmpty()) {
            queryStringBuilder.append(" and schoolname = '" + schoolname + "'");
        }
        if (province != null && !province.trim().isEmpty()) {
            queryStringBuilder.append(" and province = '" + province + "'");
        }
        if ("schoolname".equalsIgnoreCase(type)) {
            queryStringBuilder.append("\nGROUP BY schoolname, action\n" +
                    "ORDER BY schoolname, number_of_activities DESC");
        } else {
            queryStringBuilder.append("\nGROUP BY province, action\n" +
                    "ORDER BY province, number_of_activities DESC");
        }
        System.out.println("sql ::" + queryStringBuilder.toString());
        return (List<Object[]>) createSQLQuery(context, queryStringBuilder.toString()).getResultList();
    }
}
