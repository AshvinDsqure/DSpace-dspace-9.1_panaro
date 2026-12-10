/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao;

import org.dspace.content.Collection;
import org.dspace.content.Community;
import org.dspace.content.Event;
import org.dspace.content.MetadataField;
import org.dspace.content.dto.DSpaceObjectCountDTO;
import org.dspace.core.Context;
import org.dspace.eperson.EPerson;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface EventDAO extends DSpaceObjectLegacySupportDAO<Event>{
    public int countByItemId(Context context, UUID itemid) throws SQLException;
    public int countItemByType(Context context, Integer action,Integer type) throws SQLException;
    public int countItemByDateTypeandCountry(Context context, Integer action,Integer datetype,String type,UUID collectionorcomunityid,String country) throws SQLException;

    public int countByCollectionid(Context context, Collection collection) throws SQLException;
    public int countByCommunityid(Context context, Community community) throws SQLException;

    public List<DSpaceObjectCountDTO> getTopViewItemCount(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException;

    public List<DSpaceObjectCountDTO> getTopDownloadCount(Context context, Integer top) throws SQLException;


    public List<String> getTopViewItemCountByCountry(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException;
    public List<String> getTopViewItemCountBytitle(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String title) throws SQLException;
    public List<Object[]> getItemAnalytics(Context context, Integer action,Integer datetype,Integer top,String type,UUID itemid) throws SQLException;

    public List<Object[]> getTopViewItemCountByCountryName(Context context, Integer action,Integer datetype,Integer top,String countryname,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> getTopTrandingViewItemCountByItemid(Context context, Integer action,Integer datetype,Integer top,UUID itemid,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> getTopViewItemCountByItemid(Context context, Integer action,Integer datetype,Integer top,UUID dspaceobjectid) throws SQLException;
    public List<Object[]> getTopViewItemCountByItem(Context context, Integer action,Integer datetype,Integer top,UUID dspaceobjectid,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> getTopViewandserchCountByCountryName(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> getMostViewBarchart(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> getMostViewBarchartByCountry(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException;

    public List<Object[]> getTopViewandserchCountByCountryMap(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> getTopViewandserchCountByCountryMapcountry(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String country) throws SQLException;

    public List<Object[]> getTopViewByCommunity(Context context, Integer action,Integer datetype,Integer top,String type) throws SQLException;
    public List<Object[]> getTrendingSearches(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> getTrendingCommunity(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,MetadataField metadataField) throws SQLException;

    public List<Object[]> getTrendingSearcheLineChart(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String titile) throws SQLException;
    public List<Object[]> getTrendingSearcheMap(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String title) throws SQLException;
    public List<Object[]> getTrandingCommunityMap(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String title,MetadataField metadataField) throws SQLException;
    public List<Object[]> getTrandingCommunityMapArea(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String title,MetadataField metadataField) throws SQLException;

    public List<Object[]> getTrandingserchMapArea(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String title) throws SQLException;

    public List<String> getCountries(Context context,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException;

    public List<Object[]> getTrendingTypes(Context context,Integer top,Integer datetype,String type,UUID collectioncommunity,MetadataField metadataField) throws SQLException;

    public List<String> getTrendingTypesDaterange(Context context,Integer top,Integer datetype,String type,UUID collectioncommunity,MetadataField metadataField) throws SQLException;

    public List<UUID> getTrendingTypes(Context context,Integer action,Integer datetype,Integer top,MetadataField metadataField) throws SQLException;


    public List<Object[]> getTrendingTypesLineChart(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String Trandingtype,MetadataField metadataField) throws SQLException;

    public List<Object[]> getTrendingTypeExeleData(Context context, Integer action, Integer datetype, String type, UUID collectionorcomunityid, MetadataField metadataField) throws SQLException;

    public List<Object[]> getTrendingCommunityLineChart(Context context, Integer action,Integer datetype,Integer top,String type,String title,UUID collectionorcomunityid,MetadataField metadataField) throws SQLException;

    public List<Object[]> getTrendingTypesData(Context context,Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String trendingTypes,MetadataField metadataField) throws SQLException;

    public int getTrendingTypesTotalhint(Context context,Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String trendingTypes,MetadataField metadataField) throws SQLException;
    public int getHintByAction(Context context,Integer action,Integer datetype,String type,UUID collectionorcomunityid,String title) throws SQLException;

    public int getTrendingCommunityhint(Context context,Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String trendingTypes,MetadataField metadataField) throws SQLException;

    public List<Object[]> getTopViewandserchCountByCountry(Context context, Integer action,Integer datetype,Integer top,String type,UUID collectionorcomunityid,String country) throws SQLException;

    public int getTotalViewCountByItemid(Context context,UUID itemid,Integer action,String type,UUID collectionorcomunityid) throws SQLException;

    public int getTotalViewCountByActionandItemandDateType(Context context,UUID itemid,Integer action,Integer datetype,String type,UUID collectionorcomunityid) throws SQLException;
    public List<Object[]> findAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user, Integer action) throws SQLException;
    public int countfindAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user,Integer action) throws SQLException;

    public List<Object[]> findAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user, Integer action, String usertype, String schoolname, String province) throws SQLException;
    public int countfindAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user,Integer action, String usertype, String schoolname, String province) throws SQLException;

    public Event getEventById(Context context,UUID uuid);
    public List<DSpaceObjectCountDTO> getTopMostViewBarchartContry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException;

    public List<String> getByType(Context context, Integer type) throws SQLException;

    public List<Object[]> findActivityByType(Context context, String type) throws SQLException;

    public List<Object[]> findActivityByType(Context context, String type, Date startDate, Date endDate,
                                              EPerson user, Integer action, String usertype,
                                              String schoolname, String province) throws SQLException;

}
