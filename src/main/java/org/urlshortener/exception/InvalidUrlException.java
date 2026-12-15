package org.urlshortener.exception;

public class InvalidUrlException extends RuntimeException{
    public InvalidUrlException(String msg){
        super("Invalid url due to : " + msg);
    }
}
