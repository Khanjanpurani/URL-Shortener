package org.urlshortener.dtos;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.BitcoinAddress;

//ADDED THIS CONSTRAINT SO SAME USER SENDING SAME URL TO SHORTEN AND THAT REQs COMES AT SAME TIME CREATING RACE CONDITION
@Entity
@Table(name = "url", uniqueConstraints = {@UniqueConstraint(
                name = "uk_user_url_hash",
                columnNames = {"user_id", "url_hash"})})
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)// EXPLORE DIFF GENERATION TYPE
   // @GeneratedValue(strategy = GenerationType.SEQUENCE) -- WHY THIS WORKS WITH POSTGRES ONLY NOT WITH MYSQL
    private long id;
    //@Column(unique = true, nullable = false)
    //@Column(unique = true)//HAD TO REMOVE NULLABLE FROM HERE AS FLOW OF SAVING AND GENERATING THE SHORTENED URL
    // Case-sensitive Base62 ID SO 6A and 6a CAN BE INSERTED AND UPDATED WITHOUT GIVING SQL INTEGRITY EXCEPTION
    @Column(unique = true, columnDefinition = "VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin")
    private String encodedUrlId;

    @Column(length = 2048)
    @Size(max = 2048)
    private String url;

   // @Column( unique = true)BCZ THIS HAPPENS IT ALL USER LEVEL SO WILL HAVE TO ADD FOR PER USER
   @Column(name = "url_hash")
    private String urlHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
