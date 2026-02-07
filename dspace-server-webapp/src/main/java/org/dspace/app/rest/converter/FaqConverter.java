/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import org.dspace.app.rest.model.FaqRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.content.Faq;
import org.dspace.core.Context;
import org.springframework.stereotype.Component;

@Component
public class FaqConverter extends DSpaceObjectConverter<Faq, FaqRest> {
    @Override
    public Class<Faq> getModelClass() {
        return Faq.class;
    }

    @Override
    protected FaqRest newInstance() {
        return new FaqRest();
    }

    public FaqRest convert(Faq obj, Projection projection) {
        FaqRest rest = new FaqRest();
        if (obj.getAnswers() != null) {
            rest.setAnswers(obj.getAnswers());
        }
        if (obj.getQuestion() != null) {
            rest.setQuestion(obj.getQuestion());
        }
        if (obj.getStatus() != null) {
            rest.setStatus(obj.getStatus());
        }
        if (obj.getCreateddate() != null) {
            rest.setActiondate(obj.getCreateddate());
        }
        if(obj.getIndex()!=null){
            rest.setIndex(obj.getIndex());
        }

        rest.setIsdelete(obj.getIsdelete());
        rest.setUuid(obj.getID().toString());
        return rest;
    }

    public FaqRest convert(Faq obj) {
        FaqRest rest = new FaqRest();
        if (obj.getAnswers() != null) {
            rest.setAnswers(obj.getAnswers());
        }
        if (obj.getQuestion() != null) {
            rest.setQuestion(obj.getQuestion());
        }
        if (obj.getStatus() != null) {
            rest.setStatus(obj.getStatus());
        }
        rest.setIsdelete(obj.getIsdelete());
        if (obj.getID().toString() != null) {
            rest.setUuid(obj.getID().toString());
        }
        if (obj.getCreateddate() != null) {
            rest.setActiondate(obj.getCreateddate());
        }
        if(obj.getIndex()!=null){
            rest.setIndex(obj.getIndex());
        }
        return rest;
    }

    public Faq convert(Context context, FaqRest rest) throws Exception {
        Faq obj = new Faq();
        if (rest.getAnswers() != null) {
            obj.setAnswers(rest.getAnswers());
        }
        if (rest.getQuestion() != null) {
            obj.setQuestion(rest.getQuestion());
        }
        if (rest.getStatus() != null) {
            obj.setStatus(rest.getStatus());
        }
        if(rest.getIndex()!=null){
            obj.setIndex(rest.getIndex());
        }

        return obj;
    }

    public Faq convert(Context context, Faq obj, FaqRest rest) throws Exception {
        if (rest.getAnswers() != null) {
            obj.setAnswers(rest.getAnswers());
        }
        if (rest.getQuestion() != null) {
            obj.setQuestion(obj.getQuestion());
        }
        if (rest.getStatus() != null) {
            obj.setStatus(obj.getStatus());
        }
        if(rest.getIndex()!=null){
            obj.setIndex(rest.getIndex());
        }
        return obj;
    }
}
