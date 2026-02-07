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
import org.dspace.app.rest.converter.FaqConverter;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.FaqRest;
import org.dspace.app.rest.model.PageMasterRest;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.Faq;
import org.dspace.content.PageMaster;
import org.dspace.content.service.FaqService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Component(FaqRest.CATEGORY + "." + FaqRest.PLURAL_NAME)
public class FaqRepository extends DSpaceObjectRestRepository<Faq, FaqRest> {

    private static final Logger log = org.apache.logging.log4j.LogManager.getLogger(FaqRepository.class);
    @Autowired
    FaqService faqService;
    @Autowired
    FaqConverter faqConverter;

    public FaqRepository(FaqService dsoService) {
        super(dsoService);
    }

    @Override
    protected FaqRest createAndReturn(Context context)
            throws AuthorizeException {
        // this need to be revisited we should receive an EPersonRest as input
        HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
        ObjectMapper mapper = new ObjectMapper();
        FaqRest faqRest = null;
        Faq faq = null;
        Integer index=1;
        try {
            faqRest = mapper.readValue(req.getInputStream(), FaqRest.class);
            int t=faqService.getCountByStatus(context,faqRest.getStatus());
            index=index+t;
            faqRest.setIndex(index);
            faq = createFaqFromRestObject(context, faqRest);
        } catch (Exception e1) {
            e1.printStackTrace();
            throw new UnprocessableEntityException("error parsing the body... maybe this is not the right error code");
        }
        return faqConverter.convert(faq, utils.obtainProjection());
    }

    private Faq createFaqFromRestObject(Context context, FaqRest FaqRest) throws AuthorizeException {
        Faq faq = new Faq();
        try {
            faq = faqConverter.convert(context, FaqRest);
            faqService.create(context, faq);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return faq;
    }

    @Override
    protected FaqRest put(Context context, HttpServletRequest request, String apiCategory, String model, UUID id,
                          JsonNode jsonNode) {

        try {
            FaqRest faqRest = null;
            faqRest = new Gson().fromJson(jsonNode.toString(), FaqRest.class);
            Faq faq = faqService.find(context, id);
            if (faq != null) {
                if (faqRest.getQuestion() != null) {
                    faq.setQuestion(faqRest.getQuestion());
                }
                if (faqRest.getAnswers() != null) {
                    faq.setAnswers(faqRest.getAnswers());
                }
                if (faqRest.getIsdelete() != null) {
                    faq.setIsdelete(faqRest.getIsdelete());
                }
                if (faqRest.getIndex() != null) {
                    faq.setIndex(faqRest.getIndex());
                }
                faqService.update(context, faq);
                faqRest = faqConverter.convert(faq, utils.obtainProjection());
                context.commit();
            }
            return faqRest;
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("erro"+e.getMessage());
        }
    }

    @Override
    public FaqRest findOne(Context context, UUID uuid) {
        FaqRest faqRest = null;
        try {
            Optional<Faq> faq = Optional.ofNullable(faqService.find(context, uuid));
            if (faq.isPresent()) {
                faqRest = faqConverter.convert(faq.get(), utils.obtainProjection());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return faqRest;
    }

    //isdelete false all FAQ gets for this findAll API!
    @Override
    public Page<FaqRest> findAll(Context context, Pageable pageable)  {
        List<FaqRest>faqRests=null;
        try {
            int count = faqService.countRows(context);
            List<Faq> Faq = faqService.getAllFaqbyIsDeleteFalse(context);
            if (Faq!=null) {
                faqRests = Faq.stream().map(d -> {
                    return faqConverter.convert(d);
                }).collect(toList());
            }
            return new PageImpl(faqRests, pageable, count);

         }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("erro"+e.getMessage());
        }
    }
    protected void delete(Context context, UUID id) throws AuthorizeException {
        Faq faq = null;
        try {
            faq = faqService.find(context, id);
            if (faq == null) {
                throw new ResourceNotFoundException(FaqRest.CATEGORY + "." + FaqRest.NAME +
                        " with id: " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        try {
            faqService.delete(context, faq);
            context.commit();
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Class<FaqRest> getDomainClass() {
        return null;
    }

    @PreAuthorize("hasPermission(#uuid, 'ITEM', 'WRITE')")
    @SearchRestMethod(name = "searchAnswersByquestion")
    public Page<FaqRest> search(@Parameter(value = "searchstring", required = true) String searchstring, Pageable pageable) {
        try {
            Context context = obtainContext();
            Optional<List<Faq>> faqs = Optional.ofNullable(faqService.searchAnswersByquestion(context, searchstring));
            if (faqs.isPresent()) {
                return converter.toRestPage(faqs.get(), pageable, 99, utils.obtainProjection());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    @SearchRestMethod(name = "getByStatus")
    public Page<FaqRest> getByStatus(@Parameter(value = "status", required = true) String status, Pageable pageable) {
        try {
            Context context = obtainContext();
            List<FaqRest> faqRests=new ArrayList<>();
            int t=faqService.getCountByStatus(context,status);
            List<Faq> faqs = faqService.getByStatus(context, status,Math.toIntExact(pageable.getOffset()), Math.toIntExact(pageable.getPageSize()));
            if (faqs!=null) {
                faqRests = faqs.stream().map(d -> {
                    return faqConverter.convert(d);
                }).collect(toList());
            }
            return new PageImpl(faqRests, pageable, t);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
