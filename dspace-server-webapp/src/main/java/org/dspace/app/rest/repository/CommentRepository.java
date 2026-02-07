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
import org.dspace.app.rest.converter.CommentConverter;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.BookMarkRest;
import org.dspace.app.rest.model.CommentRest;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.Comment;
import org.dspace.content.Item;
import org.dspace.content.service.CommentService;
import org.dspace.content.service.ItemService;
import org.dspace.core.Context;
import org.dspace.dmsenum.CommentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import javax.persistence.NoResultException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Component(CommentRest.CATEGORY + "." + CommentRest.PLURAL_NAME)
public class CommentRepository extends DSpaceObjectRestRepository<Comment, CommentRest> {

    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(CommentRepository.class);
    @Autowired
    CommentService commentService;
    @Autowired
    ItemService itemService;
    @Autowired
    CommentConverter commentConverter;

    public CommentRepository(CommentService dsoService) {
        super(dsoService);
    }

    @Override
    protected CommentRest createAndReturn(Context context)
            throws AuthorizeException {
        // this need to be revisited we should receive an EPersonRest as input
        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        ObjectMapper mapper = new ObjectMapper();
        CommentRest commentRest = null;
        Comment comment = null;
        try {
            commentRest = mapper.readValue(req.getInputStream(), CommentRest.class);
            comment = createCommentFromRestObject(context, commentRest);

            System.out.println("comment item::"+comment.getItem().getID());
        } catch (Exception e1) {
            e1.printStackTrace();
            throw new UnprocessableEntityException("error parsing the body... maybe this is not the right error code");
        }
        return commentConverter.convert(comment, utils.obtainProjection());
    }

    private Comment createCommentFromRestObject(Context context, CommentRest CommentRest) throws AuthorizeException {
        Comment comment = null;
        try {
            if (context.getCurrentUser() != null) {
                comment = commentConverter.convert(context, CommentRest);
                comment.setSubmitter(context.getCurrentUser());
                comment.setStatus(CommentStatus.ACTIVE.getId());
                commentService.create(context, comment);
            } else {

                throw new AuthorizeException();
            }
        } catch (Exception e) {
            System.out.println("error:::" + e.getMessage());
            throw new RuntimeException(e.getMessage(), e);
        }
        return comment;
    }

    @Override
    protected CommentRest put(Context context, HttpServletRequest request, String apiCategory, String model, UUID id,
                              JsonNode jsonNode) {
        ObjectMapper mapper = new ObjectMapper();
        CommentRest commentRest=null;
        try {
            commentRest = mapper.readValue(jsonNode.toString(), CommentRest.class);
            Comment comment = commentService.find(context, id);
            if (comment == null) {
                throw new ResourceNotFoundException("Comment  field with id: " + id + " not found");
            }
            comment = commentConverter.convertforupdate(context, comment, commentRest);
            comment.setFlagby(context.getCurrentUser());
            commentService.update(context, comment);
            commentRest = commentConverter.convert(comment, utils.obtainProjection());
            context.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return commentRest;
    }

    @Override
    public CommentRest findOne(Context context, UUID uuid) {
        CommentRest commentRest = null;
        try {
            Optional<Comment> comment = Optional.ofNullable(commentService.find(context, uuid));
            if (comment.isPresent()) {
                commentRest = commentConverter.convert(comment.get(), utils.obtainProjection());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return commentRest;
    }

    @Override
    public Page<CommentRest> findAll(Context context, Pageable pageable) {
        int total = 0;
        List<Comment> comments = null;
        List<CommentRest> commentsrest = null;

        try {
            total = commentService.countRows(context);
            comments = commentService.findAll(context,
                    Math.toIntExact(pageable.getPageSize()), Math.toIntExact(pageable.getOffset()));

            if (comments != null) {
                commentsrest = comments.stream().map(d -> {
                    return commentConverter.convert(d, utils.obtainProjection());
                }).collect(toList());
            }
            return new PageImpl(commentsrest, pageable, total);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
    }

    protected void delete(Context context, UUID id) throws AuthorizeException {
        Comment comment = null;
        try {
            comment = commentService.find(context, id);
            if (comment == null) {
                throw new ResourceNotFoundException(CommentRest.CATEGORY + "." + CommentRest.NAME +
                        " with id: " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        try {
            commentService.delete(context, comment);
            context.commit();
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @SearchRestMethod(name = "getCommentsByItemId")
    public Page<CommentRest> getComments(@Parameter(value = "itemid", required = true) UUID itemid, Pageable pageable) {
        try {
            Context context = obtainContext();
            long total = commentService.countComment(context, itemid, CommentStatus.ACTIVE.getId());
            List<Comment> witems = commentService.getComments(context, itemid, CommentStatus.ACTIVE.getId(), Math.toIntExact(pageable.getOffset()), Math.toIntExact(pageable.getPageSize()));
            List<CommentRest> rests = witems.stream().map(d -> {
                return commentConverter.convert(d, utils.obtainProjection());
            }).collect(Collectors.toList());
            return new PageImpl(rests, pageable, total);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @SearchRestMethod(name = "getCommentsByModReader")
    public Page<CommentRest> getCommentsByType(Pageable pageable) {
        try {
            Context context = obtainContext();
            long total = commentService.countCommentByType(context, CommentStatus.UNDER.getId());
            List<Comment> witems = commentService.getCommentbyType(context, CommentStatus.UNDER.getId(), Math.toIntExact(pageable.getOffset()), Math.toIntExact(pageable.getPageSize()));
            List<CommentRest> rests = witems.stream().map(d -> {
                return commentConverter.convert(d, utils.obtainProjection());
            }).collect(Collectors.toList());
            return new PageImpl(rests, pageable, total);

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @SearchRestMethod(name = "getRaitingAvg")
    public CommentRest getRaitingAvg(@Parameter(value = "itemid", required = true) UUID itemid) {
        CommentRest commentRest = null;
        try {
            Context context = obtainContext();
            Item item = itemService.find(context, itemid);
            Map<Integer, Integer> raitingmap = commentService.getAllRatingByaggregationByItemID(context, item);
            commentRest = new CommentRest();
            commentRest.setRaitingmap(raitingmap);
            return commentRest;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @SearchRestMethod(name = "getAvgRaiting")
    public CommentRest getAvgRaiting(@Parameter(value = "itemid", required = true) UUID itemid) {
        CommentRest commentRest = new CommentRest();
        try {
            Context context = obtainContext();
            Double avgraiting = commentService.findRaitingAvg(context, itemid);
            if (avgraiting != null) {
                commentRest.setRatingcount(avgraiting.floatValue());
            } else {
                commentRest.setRatingcount(0f);
            }
            return commentRest;
        } catch (SQLException e) {
            commentRest.setRatingcount(0f);
            return commentRest;
        }
    }

    @SearchRestMethod(name = "getYourRaiting")
    public CommentRest getYourRaiting(@Parameter(value = "itemid", required = true) UUID itemid) {
        CommentRest commentRest = new CommentRest();
        try {
            Context context = obtainContext();
            if (context.getCurrentUser() != null && context.getCurrentUser().getID() != null && itemid != null) {
                Comment comment = commentService.findYourRaiting(context, itemid, context.getCurrentUser().getID());
                if (comment != null) {
                    commentRest.setRatingcount(comment.getRatingcount());
                    commentRest.setUuid(comment.getID().toString());
                } else {
                    commentRest.setRatingcount(0.f);
                }
            } else {
                commentRest.setRatingcount(0f);
            }
            return commentRest;
        } catch (NoResultException e) {
            System.out.println("error " + e.getMessage());
            return commentRest;
        } catch (SQLException e) {
            System.out.println("error " + e.getMessage());
            commentRest.setRatingcount(0f);
            return commentRest;
        } catch (Exception e) {
            System.out.println("error " + e.getMessage());
            commentRest.setRatingcount(0f);
            return commentRest;
        }
    }

    @Override
    public Class<CommentRest> getDomainClass() {
        return null;
    }



}