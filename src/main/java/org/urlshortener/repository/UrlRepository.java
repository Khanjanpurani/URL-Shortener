package org.urlshortener.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.urlshortener.dtos.Url;

@Repository
public interface UrlRepository extends JpaRepository<Url,Long> {


}
