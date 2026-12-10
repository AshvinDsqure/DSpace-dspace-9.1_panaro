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
import org.dspace.content.dao.EventDAO;
import org.dspace.content.dto.DSpaceObjectCountDTO;
import org.dspace.content.service.EventService;
import org.dspace.core.Context;
import org.dspace.eperson.EPerson;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class EventServiceImpl extends DSpaceObjectServiceImpl<Event> implements EventService {

    /**
     * log4j category
     */
    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(EventServiceImpl.class);
    @Autowired(required = true)
    protected EventDAO eventDAO;

    protected EventServiceImpl() {
        super();
    }

    @Override
    public Event findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }

    @Override
    public Event findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }

    @Override
    public void updateLastModified(Context context, Event dso) throws SQLException, AuthorizeException {
        update(context, dso);
        //Also fire a modified event since the item HAS been modified
        //context.addEvent(new Event(Event.ANY, Constants.ITEM, dso.getID(), null, getIdentifiers(context, dso)));
    }

    @Override
    public void delete(Context context, Event dso) throws SQLException, AuthorizeException, IOException {
        eventDAO.delete(context, dso);
    }

    @Override
    public int getSupportsTypeConstant() {
        return 0;
    }



    public void update(Context context, Event Event) throws SQLException, AuthorizeException {
        this.eventDAO.save(context, Event);
    }

    @Override
    public int countByItemId(Context context, UUID itemid) throws SQLException {
        return eventDAO.countByItemId(context, itemid);
    }

    @Override
    public int countItemByDateTypeandCountry(Context context, Integer action, Integer datetype,String type,UUID collectionorcomunityid, String country) throws SQLException {
        return eventDAO.countItemByDateTypeandCountry(context, action, datetype,type,collectionorcomunityid, country);
    }



    @Override
    public int countByCollectionid(Context context, Collection collection) throws SQLException {
        return eventDAO.countByCollectionid(context, collection);
    }

    @Override
    public int countByCommunityid(Context context, Community community) throws SQLException {
        return eventDAO.countByCommunityid(context, community);
    }

    @Override
    public int countItemByType(Context context, Integer action, Integer type) throws SQLException {
        return eventDAO.countItemByType(context, action, type);
    }

    @Override
    public List<DSpaceObjectCountDTO> getTopViewItemCount(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopViewItemCount(context, action, datetype, top, type, collectionorcomunityid);
    }

    @Override
    public List<DSpaceObjectCountDTO> getTopDownloadCount(Context context, Integer top) throws SQLException {
        return eventDAO.getTopDownloadCount(context, top);
    }

    @Override
    public List<String> getTopViewItemCountByCountry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopViewItemCountByCountry(context, action, datetype, top, type, collectionorcomunityid);
    }
    @Override
    public List<Object[]> getItemAnalytics(Context context, Integer action, Integer datetype, Integer top, String type, UUID itemid) throws SQLException {
        return eventDAO.getItemAnalytics(context,action,datetype,top,type,itemid);
    }


    @Override
    public List<Object[]> getTopViewItemCountByItem(Context context, Integer action, Integer datetype, Integer top, UUID dspaceobjectid, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopViewItemCountByItem(context, action, datetype, top, dspaceobjectid, type, collectionorcomunityid);
    }

    @Override
    public List<Object[]> getTopViewItemCountByItemid(Context context, Integer action, Integer datetype, Integer top, UUID dspaceobjectid) throws SQLException {
        return eventDAO.getTopViewItemCountByItemid(context, action, datetype, top, dspaceobjectid);
    }

    @Override
    public List<Object[]> getTopTrandingViewItemCountByItemid(Context context, Integer action, Integer datetype, Integer top, UUID itemid, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopTrandingViewItemCountByItemid(context, action, datetype, top, itemid, type, collectionorcomunityid);
    }

    @Override
    public List<Object[]> getTopViewItemCountByCountryName(Context context, Integer action, Integer datetype, Integer top, String countryname, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopViewItemCountByCountryName(context, action, datetype, top, countryname, type, collectionorcomunityid);
    }

    @Override
    public List<Object[]> getMostViewBarchart(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getMostViewBarchart(context, action, datetype, top, type,  collectionorcomunityid);

    }
    @Override
    public List<Object[]> getMostViewBarchartByCountry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getMostViewBarchartByCountry(context, action, datetype, top, type,  collectionorcomunityid);

    }

    @Override
    public List<Object[]> getTopViewandserchCountByCountryName(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopViewandserchCountByCountryName(context, action, datetype, top, type, collectionorcomunityid);

    }

    @Override
    public List<Object[]> getTopViewByCommunity(Context context, Integer action, Integer datetype, Integer top, String type) throws SQLException {
        return eventDAO.getTopViewByCommunity(context, action, datetype, top, type);

    }

    @Override
    public List<Object[]> getTopViewandserchCountByCountryMap(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopViewandserchCountByCountryMap(context, action, datetype, top, type, collectionorcomunityid);
    }

    @Override
    public List<Object[]> getTopViewandserchCountByCountryMapcountry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String country) throws SQLException {
        return eventDAO.getTopViewandserchCountByCountryMapcountry(context, action, datetype, top, type, collectionorcomunityid, country);

    }

    @Override
    public int getTotalViewCountByActionandItemandDateType(Context context, UUID itemid, Integer action, Integer datetype,String type,UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTotalViewCountByActionandItemandDateType(context,itemid,action,datetype,type,collectionorcomunityid);
    }


    @Override
    public int getTotalViewCountByItemid(Context context, UUID itemid, Integer action,String type,UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTotalViewCountByItemid(context, itemid, action,type,collectionorcomunityid);
    }

    @Override
    public List<Object[]> getTrendingSearches(Context context, Integer action, Integer datetype, Integer top, String type,UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTrendingSearches(context, action, datetype, top, type, collectionorcomunityid);
    }

    @Override
    public List<Object[]> getTrendingCommunity(Context context, Integer action, Integer datetype, Integer top, String type,UUID collectionorcomunityid) throws SQLException {
        MetadataField metadataFieldstitle = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
        return eventDAO.getTrendingCommunity(context, action, datetype, top, type,collectionorcomunityid,metadataFieldstitle);
    }

    @Override
    public List<Object[]> getTrendingSearcheMap(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid,String title) throws SQLException {
        return eventDAO.getTrendingSearcheMap(context,action,datetype,top,type,collectionorcomunityid,title);
    }

    @Override
    public List<Object[]> getTrandingserchMapArea(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String title) throws SQLException {
        return eventDAO.getTrandingserchMapArea(context,action,datetype,top,type,collectionorcomunityid,title);

    }

    @Override
    public List<Object[]> getTrandingCommunityMap(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String title) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
        return eventDAO.getTrandingCommunityMap(context,action,datetype,top,type,collectionorcomunityid,title,metadataField);

    }

    @Override
    public List<Object[]> getTrandingCommunityMapArea(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String title) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
        return eventDAO.getTrandingCommunityMapArea(context,action,datetype,top,type,collectionorcomunityid,title,metadataField);
    }

    @Override
    public List<Object[]> getTrendingSearcheLineChart(Context context, Integer action, Integer datetype, Integer top, String type,UUID collectionorcomunityid,String title) throws SQLException {
        return eventDAO.getTrendingSearcheLineChart(context, action, datetype, top, type,collectionorcomunityid,title);
    }



    @Override
    public List<String> getCountries(Context context,Integer datetype,Integer top,String type,UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getCountries(context, datetype,top,type,collectionorcomunityid);
    }

    @Override
    public List<Object[]> getTrendingTypes(Context context, Integer top,Integer datetype,String type,UUID collectioncommunity) throws SQLException {
        MetadataField metadataFieldstitle = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "type", null);
        //System.out.println("::MetadataField::ID:"+metadataFieldstitle.getID());
        //System.out.println("::MetadataField::element:"+metadataFieldstitle.getElement());
        return eventDAO.getTrendingTypes(context, top,datetype,type,collectioncommunity,metadataFieldstitle);
    }

    @Override
    public List<UUID> getTrendingTypes(Context context, Integer action, Integer datetype, Integer top) throws SQLException {
        MetadataField metadataFieldstitle = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "type", null);
        return eventDAO.getTrendingTypes(context, action, datetype, top,metadataFieldstitle);
    }

    @Override
    public List<String> getTrendingTypesDaterange(Context context, Integer top, Integer datetype,String type,UUID collectioncommunity) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "type", null);
        return eventDAO.getTrendingTypesDaterange(context,top,datetype,type,collectioncommunity,metadataField);
    }

    @Override
    public List<Object[]> getTrendingTypesLineChart(Context context, Integer action, Integer datetype, Integer top, String type,UUID collectioncommunityid, String Trandingtype) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "type", null);
        return eventDAO.getTrendingTypesLineChart(context, action, datetype, top, type,collectioncommunityid, Trandingtype,metadataField);
    }

    @Override
    public List<Object[]> getTrendingCommunityLineChart(Context context, Integer action,Integer datetype,Integer top,String type,String title,UUID collectionorcomunityid) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
        return eventDAO.getTrendingCommunityLineChart(context, action, datetype, top, type, title,collectionorcomunityid,metadataField);
    }

    @Override
    public List<Object[]> getTrendingTypeExeleData(Context context, Integer action, Integer datetype, String type, UUID collectionorcomunityid) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "type", null);
        return eventDAO.getTrendingTypeExeleData(context,action,datetype,type,collectionorcomunityid,metadataField);
    }

    @Override
    public int getTrendingTypesTotalhint(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String trendingTypes) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "type", null);
        return eventDAO.getTrendingTypesTotalhint(context, action, datetype, top, type, collectionorcomunityid, trendingTypes,metadataField);
    }

    @Override
    public int getHintByAction(Context context, Integer action, Integer datetype,String type,UUID collectionorcomunityid,String title) throws SQLException {
        return eventDAO.getHintByAction(context, action, datetype,type,collectionorcomunityid,title);
    }

    @Override
    public int getTrendingCommunityhint(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String trendingTypes) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
        return eventDAO.getTrendingCommunityhint(context,action,datetype,top,type,collectionorcomunityid,trendingTypes,metadataField);
    }

    @Override
    public List<Object[]> getTopViewandserchCountByCountry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String country) throws SQLException {
        return eventDAO.getTopViewandserchCountByCountry(context, action, datetype, top, type, collectionorcomunityid, country);
    }

    @Override
    public List<Object[]> getTrendingTypesData(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid, String trendingTypes) throws SQLException {
        MetadataField metadataField = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "type", null);
        return eventDAO.getTrendingTypesData(context, action, datetype, top, type, collectionorcomunityid, trendingTypes,metadataField);
    }

    @Override
    public List<Object[]> findAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user, Integer action) throws SQLException{
        return findAllByCurrentDate(context, limit, offset, startDate, endDate, user, action, null, null, null);
    }

    @Override
    public List<Object[]> findAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user, Integer action, String usertype, String schoolname, String province) throws SQLException {
        return eventDAO.findAllByCurrentDate(context,limit,offset,startDate,endDate,user,action,usertype,schoolname,province);
    }

    @Override
    public int countfindAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user,Integer action) throws SQLException {
        return countfindAllByCurrentDate(context, limit, offset, startDate, endDate, user, action, null, null, null);
    }

    @Override
    public int countfindAllByCurrentDate(Context context, Integer limit, Integer offset, Date startDate, Date endDate, EPerson user,Integer action, String usertype, String schoolname, String province) throws SQLException {
        return eventDAO.countfindAllByCurrentDate(context,limit,offset,startDate,endDate,user,action,usertype,schoolname,province);
    }

    @Override
    public Event getEventById(Context context, UUID uuid) {
        return eventDAO.getEventById(context, uuid);
    }

    @Override
    public Event find(Context context, UUID uuid) throws SQLException {
        return eventDAO.findByID(context,Event.class,uuid);
    }
    @Override
    public List<DSpaceObjectCountDTO> getTopMostViewBarchartContry(Context context, Integer action, Integer datetype, Integer top, String type, UUID collectionorcomunityid) throws SQLException {
        return eventDAO.getTopMostViewBarchartContry(context,action,datetype,top,type,collectionorcomunityid);
    }

    @Override
    public List<String> getByType(Context context, Integer type) throws SQLException {
        return eventDAO.getByType(context, type);
    }

    @Override
    public List<Object[]> findActivityByType(Context context, String type) throws SQLException {
        return eventDAO.findActivityByType(context, type);
    }

    @Override
    public List<Object[]> findActivityByType(Context context, String type, Date startDate, Date endDate,
                                              EPerson user, Integer action, String usertype,
                                              String schoolname, String province) throws SQLException {
        return eventDAO.findActivityByType(context, type, startDate, endDate, user, action,
                usertype, schoolname, province);
    }

}