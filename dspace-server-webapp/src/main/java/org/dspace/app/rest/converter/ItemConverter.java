/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.dspace.app.rest.model.ItemRest;
import org.dspace.app.rest.model.MetadataValueList;
import org.dspace.app.rest.projection.Projection;
import org.dspace.app.rest.utils.ContextUtil;
import org.dspace.content.Item;
import org.dspace.content.MetadataField;
import org.dspace.content.MetadataSchemaEnum;
import org.dspace.content.MetadataValue;
import org.dspace.content.dto.ItemCountsDTO;
import org.dspace.content.service.*;
import org.dspace.core.Context;
import org.dspace.discovery.IndexableObject;
import org.dspace.dmsenum.CommentStatus;
import org.dspace.services.model.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * This is the converter from/to the Item in the DSpace API data model and the
 * REST data model
 *
 * @author Andrea Bollini (andrea.bollini at 4science.it)
 */
@Component
public class ItemConverter
        extends DSpaceObjectConverter<Item, ItemRest>
        implements IndexableObjectConverter<Item, ItemRest> {

    @Autowired
    private ItemService itemService;

    @Autowired
    EPersonConverter ePersonConverter;

    @Autowired
    private MetadataFieldService metadataFieldService;

    @Autowired
    private BitstreamService bitstreamService;
    @Autowired
    private CommentService commentService;

    @Autowired
    EventService eventService;

    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(ItemConverter.class);

    @Override
    public ItemRest convert(Item obj, Projection projection) {
        Context context = getContext();
        ItemRest item = super.convert(obj, projection);
        item.setInArchive(obj.isArchived());
        item.setDiscoverable(obj.isDiscoverable());
        item.setWithdrawn(obj.isWithdrawn());
        item.setLastModified(obj.getLastModified());

        List<MetadataValue> entityTypes =
            itemService.getMetadata(obj, "dspace", "entity", "type", Item.ANY, false);
        if (CollectionUtils.isNotEmpty(entityTypes) && StringUtils.isNotBlank(entityTypes.get(0).getValue())) {
            item.setEntityType(entityTypes.get(0).getValue());
        }

        try {
            MetadataField metadataFields = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
            ItemCountsDTO itemCounts= itemService.getItemCounts(context,obj.getID(),metadataFields);
            if(itemCounts!=null) {
                item.setDownload(itemCounts.getTotaldownload());
                item.setBitstreamcount(itemCounts.getBitstreamcount());
                item.setCommentcount(itemCounts.getCommentcount());
                item.setRatingcount(itemCounts.getRatingcount());
                item.setViewcount(itemCounts.getViewcount());
                item.setRatinavg(itemCounts.getRatinavg());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return item;
    }
    public ItemRest convertbyProductivityreport(Item obj, Projection projection) {
        Context context = getContext();
        ItemRest item = super.convert(obj, projection);
        item.setInArchive(obj.isArchived());
        item.setDiscoverable(obj.isDiscoverable());
        item.setWithdrawn(obj.isWithdrawn());
        item.setLastModified(obj.getLastModified());
        item.setHierarchy(obj.getOwningCollection().getName());
        item.setSubmitter(ePersonConverter.convert(obj.getSubmitter(),projection));
        List<MetadataValue> entityTypes =
                itemService.getMetadata(obj, "dspace", "entity", "type", Item.ANY, false);
        if (CollectionUtils.isNotEmpty(entityTypes) && StringUtils.isNotBlank(entityTypes.get(0).getValue())) {
            item.setEntityType(entityTypes.get(0).getValue());
        }
        try {


            MetadataField metadataFields = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
            ItemCountsDTO itemCounts= itemService.getItemCounts(context,obj.getID(),metadataFields);
            if(itemCounts!=null) {
                item.setDownload(itemCounts.getTotaldownload());
                item.setBitstreamcount(itemCounts.getBitstreamcount());
                item.setCommentcount(itemCounts.getCommentcount());
                item.setRatingcount(itemCounts.getRatingcount());
                item.setViewcount(itemCounts.getViewcount());
                item.setRatinavg(itemCounts.getRatinavg());
            }

            //int bitstreamcount = bitstreamService.countByItem(context, obj, metadataFields);
//            int commentcount = commentService.countComment(context, obj.getID(), CommentStatus.ACTIVE.getId());
//            int ratingcount = commentService.ratingCount(context, obj.getID());
//            int ratinavg = commentService.findRaitingAvg(context, obj.getID()).intValue();
//            int viewcount = eventService.countByItemId(context, obj.getID());
//            int totaldownload=eventService.getTotalViewCountByItemid(context,obj.getID(),4096,null,null);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return item;
    }
    public Item convert(ItemRest obj, Context context) throws SQLException {
        Item item = null;
        if (obj.getUuid() != null && obj.getUuid().trim().length() != 0) {
            item = itemService.find(context, UUID.fromString(obj.getUuid()));
        }
        return item;
    }
    private Context getContext() {
        Request currentRequest = requestService.getCurrentRequest();
        if (currentRequest != null) {
            return ContextUtil.obtainContext(currentRequest.getHttpServletRequest());
        }
        return null;
    }
    public ItemRest convertrbybook(Item obj, Projection projection) {
        Context context = getContext();
        ItemRest item = new ItemRest();

        System.out.println("obj.getID().toString()::"+obj.getID().toString());
        item.setId(obj.getID().toString());
        item.setUuid(obj.getID().toString());

        item.setInArchive(obj.isArchived());
        item.setDiscoverable(obj.isDiscoverable());
        item.setWithdrawn(obj.isWithdrawn());
        item.setLastModified(obj.getLastModified());
        List<MetadataValue> entityTypes =
                itemService.getMetadata(obj, "dspace", "entity", "type", Item.ANY, false);
        if (CollectionUtils.isNotEmpty(entityTypes) && StringUtils.isNotBlank(entityTypes.get(0).getValue())) {
            item.setEntityType(entityTypes.get(0).getValue());
        }
        try {
            MetadataField metadataFields = metadataFieldService.findByElement(context, MetadataSchemaEnum.DC.getName(), "title", null);
//            int bitstreamcount = bitstreamService.countByItem(context, obj, metadataFields);
//            int commentcount = commentService.countComment(context, obj.getID(), CommentStatus.ACTIVE.getId());
//            int ratingcount = commentService.ratingCount(context, obj.getID());
//            int ratinavg = commentService.findRaitingAvg(context, obj.getID()).intValue();
//            int viewcount = eventService.countByItemId(context, obj.getID());
//            item.setBitstreamcount(bitstreamcount);
//            item.setCommentcount(commentcount);
//            item.setRatingcount(ratingcount);
//            item.setViewcount(viewcount);
//            item.setRatinavg(ratinavg);

            ItemCountsDTO itemCounts= itemService.getItemCounts(context,obj.getID(),metadataFields);
            if(itemCounts!=null) {
                item.setDownload(itemCounts.getTotaldownload());
                item.setBitstreamcount(itemCounts.getBitstreamcount());
                item.setCommentcount(itemCounts.getCommentcount());
                item.setRatingcount(itemCounts.getRatingcount());
                item.setViewcount(itemCounts.getViewcount());
                item.setRatinavg(itemCounts.getRatinavg());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return item;
    }

    /**
     * Retrieves the metadata list filtered according to the hidden metadata configuration
     * When the context is null, it will return the metadatalist as for an anonymous user
     * When the context is not null, it will return the full metadata list if the user
     * is allowed to edit the item or if the user is an admin. Otherwise, it will
     * return the metadata list filtered according to the hidden metadata configuration
     * Overrides the parent method to include virtual metadata
     * @param context The context
     * @param obj     The object of which the filtered metadata will be retrieved
     * @return A list of object metadata (including virtual metadata) filtered based on the hidden metadata
     * configuration
     */
    @Override
    public MetadataValueList getPermissionFilteredMetadata(Context context, Item obj) {
        List<MetadataValue> fullList = itemService.getMetadata(obj, Item.ANY, Item.ANY, Item.ANY, Item.ANY, true);
        List<MetadataValue> returnList = new LinkedList<>();
        try {
            if (obj.isWithdrawn() && (Objects.isNull(context) ||
                                      Objects.isNull(context.getCurrentUser()) ||
                !authorizeService.isAdmin(context, obj))) {
                return new MetadataValueList(List.of());
            }
            if (context != null && (authorizeService.isAdmin(context) || itemService.canEdit(context, obj))) {
                return new MetadataValueList(fullList);
            }
            for (MetadataValue mv : fullList) {
                MetadataField metadataField = mv.getMetadataField();
                if (!metadataExposureService
                        .isHidden(context, metadataField.getMetadataSchema().getName(),
                                  metadataField.getElement(),
                                  metadataField.getQualifier())) {
                    returnList.add(mv);
                }
            }
        } catch (SQLException e) {
            log.error("Error filtering item metadata based on permissions", e);
        }
        return new MetadataValueList(returnList);
    }

    @Override
    protected ItemRest newInstance() {
        return new ItemRest();
    }

    @Override
    public Class<Item> getModelClass() {
        return Item.class;
    }

    @Override
    public boolean supportsModel(IndexableObject idxo) {
        return idxo.getIndexedObject() instanceof Item;
    }
}
