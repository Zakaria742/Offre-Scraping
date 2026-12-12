package com.example.cv;

/** User-facing failure while reading a CV PDF. */
public class CvParseException extends Exception {

    public CvParseException(String message) {
        super(message);
    }

    public CvParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
