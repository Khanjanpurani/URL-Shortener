package org.urlshortener.dtos;

import jakarta.persistence.*;

@Entity
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)// EXPLORE DIFF GENERATION TYPE
   // @GeneratedValue(strategy = GenerationType.SEQUENCE) -- WHY THIS WORKS WITH POSTGRES ONLY NOT WITH MYSQL
    private long id;
    //@Column(unique = true, nullable = false)
    @Column(unique = true)//HAD TO REMOVE NULLABLE FROM HERE AS FLOW OF SAVING AND GENERATING THE SHORTENED URL
    private String encodedUrlId;
    private String url;

    public Url(String encodedUrlId, String url) {
        this.encodedUrlId = encodedUrlId;
        this.url = url;
    }

    public Url() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getEncodedUrlId() {
        return encodedUrlId;
    }

    public void setEncodedUrlId(String encodedUrlId) {
        this.encodedUrlId = encodedUrlId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
