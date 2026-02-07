/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.exception;

public class FieldBlankOrNullException extends Exception{

    public FieldBlankOrNullException() {
        super();
    }
    public FieldBlankOrNullException(String message) {
        super(message);
    }
    public FieldBlankOrNullException(String message, Throwable cause) {
        super(message, cause);
    }
}
