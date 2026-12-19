package org.urlshortener.dtos;

import jakarta.persistence.*;
import org.hibernate.validator.constraints.BitcoinAddress;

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
    @Column( unique = true)
    private String urlHash;

    public Url(String encodedUrlId, String url,String urlHash) {
        this.encodedUrlId = encodedUrlId;
        this.url = url;
        this.urlHash = urlHash;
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

    public String getUrlHash() {
        return urlHash;
    }

    public void setUrlHash(String urlHash) {
        this.urlHash = urlHash;
    }
}
