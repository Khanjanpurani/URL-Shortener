package org.urlshortener.exception;

public class UrlNotFoundException extends RuntimeException{
    public UrlNotFoundException (){
        super("url not found ");
    }

}
