/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.Logger;
import org.dspace.app.rest.Parameter;
import org.dspace.app.rest.SearchRestMethod;
import org.dspace.app.rest.converter.BookMarkConverter;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.BookMarkRest;
import org.dspace.app.rest.model.CommentRest;
import org.dspace.app.rest.model.PageMasterRest;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.BookMark;
import org.dspace.content.Faq;
import org.dspace.content.PageMaster;
import org.dspace.content.service.BookMarkService;
import org.dspace.core.Context;
import org.dspace.dmsenum.CommentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import javax.persistence.NoResultException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Component(BookMarkRest.CATEGORY + "." + BookMarkRest.PLURAL_NAME)
public class BookMarkRepository extends DSpaceObjectRestRepository<BookMark, BookMarkRest> {

    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(BookMarkRepository.class);
    @Autowired
    BookMarkService BookMarkService;
    @Autowired
    BookMarkConverter BookMarkConverter;

    public BookMarkRepository(BookMarkService dsoService) {
        super(dsoService);
    }

    @Override
    protected BookMarkRest createAndReturn(Context context)
            throws AuthorizeException {
        // this need to be revisited we should receive an EPersonRest as input
        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        ObjectMapper mapper = new ObjectMapper();
        BookMarkRest bookMarkRest = null;
        BookMark bookMark = null;
        try {
            String jsonBody = new BufferedReader(new InputStreamReader(req.getInputStream()))
                    .lines().collect(Collectors.joining("\n"));
            System.out.println("Incoming JSON: " + jsonBody);

            bookMarkRest = mapper.readValue(jsonBody, BookMarkRest.class);
            bookMark = createBookMarkFromRestObject(context, bookMarkRest);
        } catch (Exception e1) {
            e1.printStackTrace();
            throw new UnprocessableEntityException("error parsing the body... maybe this is not the right error code");
        }
        return BookMarkConverter.convert(bookMark, utils.obtainProjection());
    }
    private BookMark createBookMarkFromRestObject(Context context, BookMarkRest BookMarkRest) throws AuthorizeException {
        BookMark bookMark = new BookMark();
        try {
            bookMark = BookMarkConverter.convert(context, BookMarkRest);
            bookMark.setSubmitter(context.getCurrentUser());
            bookMark.setStatus(CommentStatus.ACTIVE.toString());
            BookMarkService.create(context, bookMark);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return bookMark;
    }

    @Override
    protected BookMarkRest put(Context context, HttpServletRequest request, String apiCategory, String model, UUID id,
                               JsonNode jsonNode)  {
        ObjectMapper mapper = new ObjectMapper();
        BookMarkRest bookMarkRest=null;
        try {
            BookMarkRest bookMarkRest1 = null;
            bookMarkRest = mapper.readValue(jsonNode.toString(), BookMarkRest.class);
            BookMark bookMark = BookMarkService.find(context, id);
            if (bookMark == null) {
                throw new ResourceNotFoundException("BookMark  field with id: " + id + " not found");
            }
            bookMark = BookMarkConverter.convert(context, bookMark, bookMarkRest);
            BookMarkService.update(context, bookMark);
            bookMarkRest1= BookMarkConverter.convert(bookMark, utils.obtainProjection());
            context.commit();
            return bookMarkRest1;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public BookMarkRest findOne(Context context, UUID uuid) {
        BookMarkRest BookMarkRest = null;
        try {
            Optional<BookMark> BookMark = Optional.ofNullable(BookMarkService.find(context, uuid));
            if (BookMark.isPresent()) {
               BookMarkRest= BookMarkConverter.convert(BookMark.get(), utils.obtainProjection());

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return BookMarkRest;
    }

    @Override
    public Page<BookMarkRest> findAll(Context context, Pageable pageable)  {

        List<BookMarkRest>bookMarkRests=null;
        try {
            int total = BookMarkService.countRows(context);
            List<BookMark> bookMarks = BookMarkService.findAll(context,
                    Math.toIntExact(pageable.getPageSize()), Math.toIntExact(pageable.getOffset()));
            if (bookMarks!=null) {
                bookMarkRests = bookMarks.stream().map(d -> {
                    return BookMarkConverter.convert(d,utils.obtainProjection());
                }).collect(toList());
            }
            return new PageImpl(bookMarkRests, pageable, total);

        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
        }

    protected void delete(Context context, UUID id) throws AuthorizeException {
        BookMark BookMark = null;
        try {
            BookMark = BookMarkService.find(context, id);
            if (BookMark == null) {
                throw new ResourceNotFoundException(BookMarkRest.CATEGORY + "." + BookMarkRest.NAME +
                        " with id: " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        try {
            BookMarkService.delete(context, BookMark);
            context.commit();
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @SearchRestMethod(name = "getMyBookMarkItems")
    public Page<BookMarkRest> getMyBookMarkItems(Pageable pageable) {
        try {
            Context context = obtainContext();
            long total = BookMarkService.countBookMark(context, context.getCurrentUser().getID());
            List<BookMark> witems = BookMarkService.getBookMark(context, context.getCurrentUser().getID(),Math.toIntExact(pageable.getOffset()),Math.toIntExact(pageable.getPageSize()));
            List<BookMarkRest> rests = witems.stream().map(d -> {
                return BookMarkConverter.convert(d, utils.obtainProjection());
            }).collect(Collectors.toList());
            return new PageImpl(rests, pageable, total);
      } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
    @SearchRestMethod(name = "isBookMark")
    public BookMarkRest isBookMark(@Parameter(value = "itemid", required = true) UUID itemid) {
        BookMarkRest bookMarkRest=null;
        try {
            Context context = obtainContext();
            if(context.getCurrentUser()!=null){
            BookMark bookMark=BookMarkService.getBookMark(context,itemid,context.getCurrentUser().getID());
            if(bookMark!=null) {
                bookMarkRest = BookMarkConverter.isconvert(bookMark, utils.obtainProjection());
            }}
            return bookMarkRest;
        }catch (NoResultException e){
            bookMarkRest=null;
            return bookMarkRest;
        }
        catch (Exception e) {
            e.printStackTrace();
           return bookMarkRest;
        }
    }

    @Override
    public Class<BookMarkRest> getDomainClass() {
        return null;
    }
}
