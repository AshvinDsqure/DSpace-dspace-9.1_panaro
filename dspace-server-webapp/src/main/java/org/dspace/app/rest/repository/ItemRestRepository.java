/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.repository;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.dspace.app.rest.Parameter;
import org.dspace.app.rest.SearchRestMethod;
import org.dspace.app.rest.converter.ItemConverter;
import org.dspace.app.rest.converter.MetadataConverter;
import org.dspace.app.rest.exception.DSpaceBadRequestException;
import org.dspace.app.rest.exception.RepositoryMethodNotImplementedException;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.*;
import org.dspace.app.rest.model.patch.Patch;
import org.dspace.app.rest.repository.handler.service.UriListHandlerService;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.Bundle;
import org.dspace.content.Collection;
import org.dspace.content.Item;
import org.dspace.content.Relationship;
import org.dspace.content.RelationshipType;
import org.dspace.content.WorkspaceItem;
import org.dspace.content.dto.DSpaceObjectCountDTO;
import org.dspace.content.service.*;
import org.dspace.core.Context;
import org.dspace.event.Event;
import org.dspace.services.RequestService;
import org.dspace.util.UUIDUtils;
import org.dspace.utils.DSpace;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

/**
 * This is the repository responsible to manage Item Rest object
 *
 * @author Andrea Bollini (andrea.bollini at 4science.it)
 */

@Component(ItemRest.CATEGORY + "." + ItemRest.PLURAL_NAME)
public class ItemRestRepository extends DSpaceObjectRestRepository<Item, ItemRest> {

    private static final Logger log = LogManager.getLogger(ItemRestRepository.class);

    public static final String[] COPYVIRTUAL_ALL = {"all"};
    public static final String[] COPYVIRTUAL_CONFIGURED = {"configured"};
    public static final String REQUESTPARAMETER_COPYVIRTUALMETADATA = "copyVirtualMetadata";

    @Autowired
    MetadataConverter metadataConverter;

    @Autowired
    EventService eventService;

    @Autowired
    BundleService bundleService;

    @Autowired
    WorkspaceItemService workspaceItemService;

    @Autowired
    ItemService itemService;

    @Autowired
    ItemConverter itemConverter;

    @Autowired
    CollectionService collectionService;

    @Autowired
    InstallItemService installItemService;

    @Autowired
    RelationshipService relationshipService;

    @Autowired
    RelationshipTypeService relationshipTypeService;

    @Autowired
    private UriListHandlerService uriListHandlerService;

    @Autowired
    private ObjectMapper mapper;

    public ItemRestRepository(ItemService dsoService) {
        super(dsoService);
    }

    @Override
    @PreAuthorize("hasPermission(#id, 'ITEM', 'STATUS') || hasPermission(#id, 'ITEM', 'READ')")
    public ItemRest findOne(Context context, UUID id) {
        Item item = null;
        try {
            item = itemService.find(context, id);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        if (item == null) {
            return null;
        }
        if (item.getTemplateItemOf() != null) {
            throw new DSpaceBadRequestException("Item with id: " + id + " is a template item.");
        }

        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        try {
            if (req.getParameter("embed") != null && req.getParameter("feature")!=null) {
                String owningCollectionUuidString = req.getParameter("embed");
                String feature  = req.getParameter("feature");
                if (owningCollectionUuidString.equals("feature")&&feature.equals("canEditMetadata")) {
                    //System.out.println(":::::::TRACK Event.VIEW :::::::::::");
                    this.trackDspaceEvent(context, Event.VIEW, item);
                }
            }
        } catch (Exception e) {

        }
        return converter.toRest(item, utils.obtainProjection());
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public Page<ItemRest> findAll(Context context, Pageable pageable) {
        try {
            // This endpoint only returns archived items
            long total = itemService.countArchivedItems(context);
            Iterator<Item> it = itemService.findAll(context, pageable.getPageSize(),
                Math.toIntExact(pageable.getOffset()));
            List<Item> items = new ArrayList<>();
            while (it.hasNext()) {
                items.add(it.next());
            }
            return converter.toRestPage(items, pageable, total, utils.obtainProjection());
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    @PreAuthorize("hasPermission(#id, 'ITEM', #patch)")
    protected void patch(Context context, HttpServletRequest request, String apiCategory, String model, UUID id,
                         Patch patch) throws AuthorizeException, SQLException {
        patchDSpaceObject(apiCategory, model, id, patch);
    }

    @Override
    public Class<ItemRest> getDomainClass() {
        return ItemRest.class;
    }

    @Override
    @PreAuthorize("hasPermission(#id, 'ITEM', 'DELETE')")
    protected void delete(Context context, UUID id) throws AuthorizeException {
        String[] copyVirtual =
            requestService.getCurrentRequest().getServletRequest()
                .getParameterValues(REQUESTPARAMETER_COPYVIRTUALMETADATA);

        Item item = null;
        try {
            item = itemService.find(context, id);
            if (item == null) {
                throw new ResourceNotFoundException(ItemRest.CATEGORY + "." + ItemRest.NAME +
                    " with id: " + id + " not found");
            }
            if (itemService.isInProgressSubmission(context, item)) {
                throw new UnprocessableEntityException("The item cannot be deleted. "
                    + "It's part of a in-progress submission.");
            }
            if (item.getTemplateItemOf() != null) {
                throw new UnprocessableEntityException("The item cannot be deleted. "
                    + "It's a template for a collection");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        try {
            deleteMultipleRelationshipsCopyVirtualMetadata(context, copyVirtual, item);
            itemService.delete(context, item);
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * Deletes relationships of an item which need virtual metadata to be copied to actual metadata
     * This ensures a delete call is used which can copy the metadata prior to deleting the item
     *
     * @param context     The relevant DSpace context
     * @param copyVirtual The value(s) of the copyVirtualMetadata parameter
     * @param item        The item to be deleted
     */
    private void deleteMultipleRelationshipsCopyVirtualMetadata(Context context, String[] copyVirtual, Item item)
        throws SQLException, AuthorizeException {

        if (copyVirtual == null || copyVirtual.length == 0) {
            // Don't delete nor copy any metadata here if the "copyVirtualMetadata" parameter wasn't passed. The
            // relationships not deleted in this method will be deleted implicitly by the this.delete() method
            // without copying the metadata anyway.
            return;
        }
        if (Objects.deepEquals(copyVirtual, COPYVIRTUAL_ALL)) {
            // Option 1: Copy all virtual metadata of this item to its related items. Iterate over all of the item's
            //           relationships and copy their data.
            for (Relationship relationship : relationshipService.findByItem(context, item)) {
                deleteRelationshipCopyVirtualMetadata(item, relationship);
            }
        } else if (Objects.deepEquals(copyVirtual, COPYVIRTUAL_CONFIGURED)) {
            // Option 2: Use a configuration value to determine if virtual metadata needs to be copied. Iterate over all
            //           of the item's relationships and copy their data depending on the
            //           configuration.
            for (Relationship relationship : relationshipService.findByItem(context, item)) {
                boolean copyToLeft = relationship.getRelationshipType().isCopyToLeft();
                boolean copyToRight = relationship.getRelationshipType().isCopyToRight();
                if (relationship.getLeftItem().getID().equals(item.getID())) {
                    copyToLeft = false;
                } else {
                    copyToRight = false;
                }
                relationshipService.forceDelete(obtainContext(), relationship, copyToLeft, copyToRight);
            }
        } else {
            // Option 3: Copy the virtual metadata of selected types of this item to its related items. The copyVirtual
            //           array should only contain numeric values at this point. These values are used to select the
            //           types. Iterate over all selected types and copy the corresponding values to this item's
            //           relatives.
            List<Integer> relationshipIds = parseVirtualMetadataTypes(copyVirtual);
            for (Integer relationshipId : relationshipIds) {
                RelationshipType relationshipType = relationshipTypeService.find(context, relationshipId);
                for (Relationship relationship : relationshipService
                    .findByItemAndRelationshipType(context, item, relationshipType)) {

                    deleteRelationshipCopyVirtualMetadata(item, relationship);
                }
            }
        }
    }

    private List<Integer> parseVirtualMetadataTypes(String[] copyVirtual) {
        List<Integer> types = new ArrayList<>();
        for (String typeString : copyVirtual) {
            if (!StringUtils.isNumeric(typeString)) {
                throw new DSpaceBadRequestException("parameter " + REQUESTPARAMETER_COPYVIRTUALMETADATA
                    + " should only contain a single value '" + COPYVIRTUAL_ALL[0] + "', '" + COPYVIRTUAL_CONFIGURED[0]
                    + "' or a list of numbers.");
            }
            types.add(Integer.parseInt(typeString));
        }
        return types;
    }

    /**
     * Deletes the relationship while copying the virtual metadata to the item which is **NOT** deleted
     *
     * @param itemToDelete         The item to be deleted
     * @param relationshipToDelete The relationship to be deleted
     */
    private void deleteRelationshipCopyVirtualMetadata(Item itemToDelete, Relationship relationshipToDelete)
        throws SQLException, AuthorizeException {

        boolean copyToLeft = relationshipToDelete.getRightItem().equals(itemToDelete);
        boolean copyToRight = relationshipToDelete.getLeftItem().equals(itemToDelete);

        if (copyToLeft && copyToRight) {
            //The item has a relationship with itself. Copying metadata is useless since the item will be deleted
            copyToLeft = false;
            copyToRight = false;
        }

        relationshipService.forceDelete(obtainContext(), relationshipToDelete, copyToLeft, copyToRight);
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    protected ItemRest createAndReturn(Context context) throws AuthorizeException, SQLException {
        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        String owningCollectionUuidString = req.getParameter("owningCollection");
        ItemRest itemRest = null;
        try {
            ServletInputStream input = req.getInputStream();
            itemRest = mapper.readValue(input, ItemRest.class);
        } catch (IOException e1) {
            throw new UnprocessableEntityException("Error parsing request body", e1);
        }

        if (itemRest.getInArchive() == false) {
            throw new DSpaceBadRequestException("InArchive attribute should not be set to false for the create");
        }
        UUID owningCollectionUuid = UUIDUtils.fromString(owningCollectionUuidString);
        Collection collection = collectionService.find(context, owningCollectionUuid);
        if (collection == null) {
            throw new DSpaceBadRequestException("The given owningCollection parameter is invalid: "
                + owningCollectionUuid);
        }
        WorkspaceItem workspaceItem = workspaceItemService.create(context, collection, false);
        Item item = workspaceItem.getItem();
        item.setArchived(true);
        item.setOwningCollection(collection);
        item.setDiscoverable(itemRest.getDiscoverable());
        item.setLastModified(itemRest.getLastModified());
        metadataConverter.setMetadata(context, item, itemRest.getMetadata());

        Item itemToReturn = installItemService.installItem(context, workspaceItem);

        return converter.toRest(itemToReturn, utils.obtainProjection());
    }

    @Override
    @PreAuthorize("hasPermission(#uuid, 'ITEM', 'WRITE')")
    protected ItemRest put(Context context, HttpServletRequest request, String apiCategory, String model, UUID uuid,
                           JsonNode jsonNode)
        throws RepositoryMethodNotImplementedException, SQLException, AuthorizeException {
        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        ItemRest itemRest = null;
        try {
            itemRest = mapper.readValue(jsonNode.toString(), ItemRest.class);
        } catch (IOException e1) {
            throw new UnprocessableEntityException("Error parsing request body", e1);
        }

        Item item = itemService.find(context, uuid);
        if (item == null) {
            throw new ResourceNotFoundException(apiCategory + "." + model + " with id: " + uuid + " not found");
        }

        if (StringUtils.equals(uuid.toString(), itemRest.getId())) {
            metadataConverter.setMetadata(context, item, itemRest.getMetadata());
        } else {
            throw new IllegalArgumentException("The UUID in the Json and the UUID in the url do not match: "
                + uuid + ", "
                + itemRest.getId());
        }
        return converter.toRest(item, utils.obtainProjection());
    }

    /**
     * Method to add a bundle to an item
     *
     * @param context    The context
     * @param item       The item to which the bundle has to be added
     * @param bundleRest The bundleRest that needs to be added to the item
     * @return The added bundle
     */
    public Bundle addBundleToItem(Context context, Item item, BundleRest bundleRest)
        throws SQLException, AuthorizeException {
        if (item.getBundles(bundleRest.getName()).size() > 0) {
            throw new DSpaceBadRequestException("The bundle name already exists in the item");
        }

        Bundle bundle = bundleService.create(context, item, bundleRest.getName());

        metadataConverter.setMetadata(context, bundle, bundleRest.getMetadata());
        bundle.setName(context, bundleRest.getName());

        context.commit();

        return bundle;
    }

    @Override
    protected ItemRest createAndReturn(Context context, List<String> stringList)
        throws AuthorizeException, SQLException, RepositoryMethodNotImplementedException {

        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        Item item = uriListHandlerService.handle(context, req, stringList, Item.class);
        return converter.toRest(item, utils.obtainProjection());
    }


    @SearchRestMethod(name = "getTopViewItemCount")
    public Page<ItemRest> getTopViewItemCount(
            @Parameter(value = "dateType", required = false) Integer dateType,
            @Parameter(value = "top", required = false) Integer top,
            @Parameter(value = "type", required = false) String type,
            @Parameter(value = "embed", required = false) String embed,
            @Parameter(value = "collectionorcommunityid", required = false) String collectionOrCommunityId,
            Pageable pageable) throws Exception {

        Context context = obtainContext();

        UUID collectionUUID = getCollectionUUID(collectionOrCommunityId);

        try {
            List<DSpaceObjectCountDTO> itemCounts = eventService.getTopViewItemCount(context, 256, dateType, top, type, collectionUUID);

            List<ItemRest> itemRests = itemCounts.stream()
                    .filter(this::isValidDTO)
                    .map(dto -> mapToItemRest(context, dto, dateType, top, type, collectionUUID))
                    .collect(Collectors.toList());

            return new PageImpl<>(itemRests, pageable, top);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error: " + e.getMessage());
            return null;
        }
    }

    @SearchRestMethod(name = "getTopViewItemDownloadCount")
    public Page<ItemRest> getTopViewItemDownloadCount(
            @Parameter(value = "top", required = false) Integer top,
            Pageable pageable) throws Exception {

        Context context = obtainContext();

        try {
            List<DSpaceObjectCountDTO> itemCounts = eventService.getTopDownloadCount(context,top);
            System.out.println("itemCounts::"+itemCounts.size());

            List<ItemRest> itemRests = itemCounts.stream()
                    .filter(this::isValidDTO)
                    .map(dto -> mapToItemRest(context, dto))
                    .collect(Collectors.toList());
            return new PageImpl<>(itemRests, pageable, itemCounts.size());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error: " + e.getMessage());
            return null;
        }
    }


    private UUID getCollectionUUID(String collectionOrCommunityId) {
        return UUID.fromString(collectionOrCommunityId != null ? collectionOrCommunityId : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52");
    }
    private boolean isValidDTO(DSpaceObjectCountDTO dto) {
        return dto != null && dto.getDspaceobjectid() != null;
    }
    private ItemRest mapToItemRest(Context context, DSpaceObjectCountDTO dto, Integer dateType, Integer top, String type, UUID collectionUUID) {
        try {
            UUID itemId = dto.getDspaceobjectid();
            Item item = itemService.find(context, itemId);

            if (item == null) {
                return null;
            }

            ItemRest itemRest = converter.toRest(item, utils.obtainProjection());
            itemRest.setItemCardData(buildItemCardData(context, dto, itemId, dateType, top, type, collectionUUID));
            return itemRest;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding item: " + dto.getDspaceobjectid(), e);
        }
    }
    private ItemRest mapToItemRest(Context context, DSpaceObjectCountDTO dto) {
        try {
            UUID itemId = dto.getDspaceobjectid();
            Item item = itemService.find(context, itemId);

            if (item == null) {
                return null;
            }
            ItemRest itemRest = converter.toRest(item, utils.obtainProjection());
            itemRest.setDownload(dto.getDownload());
            return itemRest;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding item: " + dto.getDspaceobjectid(), e);
        }
    }

    private ItemCardData buildItemCardData(Context context, DSpaceObjectCountDTO dto, UUID itemId, Integer dateType, Integer top, String type, UUID collectionUUID) throws SQLException {
        ItemCardData cardData = new ItemCardData();

        cardData.setTotal_View(String.valueOf(dto.getView()));
        cardData.setTotal_View_item(String.valueOf(dto.getTotalview()));
        cardData.setTotal_Downlode(String.valueOf(dto.getDownload()));
        cardData.setTotal_Downlode_Item(String.valueOf(dto.getTotaldownload()));

        cardData.setViewDataPoint(getDataPoint(context, itemId, 256, dateType, top, type, collectionUUID, "View"));
        cardData.setDownlodeDatapoint(getDownlodeDatapoint(context, itemId, 4096, dateType, top, type, collectionUUID, "Download"));

        return cardData;
    }
    private ViewDataPoint getDataPoint(Context context, UUID itemId, int action, Integer dateType, Integer top, String type, UUID collectionUUID, String name) throws SQLException {
        List<Object[]> data = eventService.getTopViewItemCountByItem(context, action, dateType, top, itemId, type, collectionUUID);

        if (data == null) {
            return null;
        }

        List<Series> series = data.stream()
                .filter(row -> row[0] != null && row[1] != null)
                .map(row -> new Series(row[1].toString(), row[0].toString()))
                .collect(Collectors.toList());

        ViewDataPoint dataPoint = new ViewDataPoint();
        dataPoint.setName(name);
        dataPoint.setSeries(series);

        return dataPoint;
    }
    private DownlodeDatapoint getDownlodeDatapoint(Context context, UUID itemId, int action, Integer dateType, Integer top, String type, UUID collectionUUID, String name) throws SQLException {
        List<Object[]> data = eventService.getTopViewItemCountByItem(context, action, dateType, top, itemId, type, collectionUUID);

        if (data == null) {
            return null;
        }

        List<Series> series = data.stream()
                .filter(row -> row[0] != null && row[1] != null)
                .map(row -> new Series(row[1].toString(), row[0].toString()))
                .collect(Collectors.toList());

        DownlodeDatapoint dataPoint = new DownlodeDatapoint();
        dataPoint.setName(name);
        dataPoint.setSeries(series);

        return dataPoint;
    }




    public static String convertToDate(String dateTimeString) {
        // Define the input format (with date, time, and milliseconds)
        try {


            // Define the input format (allowing optional milliseconds)
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss[.SSS]");

            // Parse the input string to a LocalDateTime object
            LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, inputFormatter);

            // Define the output format (yyyy-MM-dd - only date)
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            // Format the LocalDateTime to the desired date-only format
            return dateTime.format(outputFormatter);
        }catch (Exception e){
            //System.out.println("error in 1113_ItemRestController"+e.getMessage());
            return dateTimeString;
        }
    }

    @SearchRestMethod(name = "getMyBookMarkItems")
    public Page<ItemRest> getMyBookMarkItems(Pageable pageable) {
        try {
            Context context = obtainContext();
            if (context.getCurrentUser() != null) {
                UUID epersoinid = context.getCurrentUser().getID();
                int total = itemService.getCountBookMarks(context, epersoinid);
                System.out.println("total::"+total);
                List<Item> witems = itemService.getBookMarks(context, context.getCurrentUser().getID(), Math.toIntExact(pageable.getOffset()),
                        Math.toIntExact(pageable.getPageSize()));
                System.out.println("size::"+witems.size());
                List<ItemRest> rests = witems.stream().filter(d->d!=null).map(d -> {
                    return itemConverter.convert(d, utils.obtainProjection());
                }).collect(Collectors.toList());
                return new PageImpl(rests, pageable, total);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException(e.getMessage(), e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return null;
    }

    @SearchRestMethod(name = "findByStartDateAndEndDate")
    public Page<ItemRest> findByStartDateAndEndDate(
            @Parameter(value = "startdate", required = true) String startdate,
            @Parameter(value = "enddate", required = true) String enddate,
            Pageable pageable) {
        //System.out.println("::startdate::"+startdate);
        //System.out.println("::enddate::"+enddate);

        try {
            Context context = obtainContext();
            long total = itemService.countTotal(context, startdate, enddate);
            List<Item> witems = itemService.getDataTwoDateRange(context, startdate, enddate, Math.toIntExact(pageable.getOffset()),
                    Math.toIntExact(pageable.getPageSize()));
            List<ItemRest> rests = witems.stream().map(d -> {
                return itemConverter.convertbyProductivityreport(d, utils.obtainProjection());
            }).collect(Collectors.toList());
            return new PageImpl(rests, pageable, total);
            // return converter.toRestPage(witems, pageable, total, utils.obtainProjection());
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

}
