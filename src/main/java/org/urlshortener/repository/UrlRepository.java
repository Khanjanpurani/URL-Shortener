package org.urlshortener.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.urlshortener.dtos.Url;

import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url,Long> {

    //WHY USE OPTIONAL HERE WHY NOT DIRECT URL OBJECT?
    Optional<Url> findUrlByEncodedUrlId(String id);

    Optional<Url> findUrlByUrlHash(String urlHash);

    Optional<Url> findByUrlHashAndUserId(String urlHash, Integer userId);
}
