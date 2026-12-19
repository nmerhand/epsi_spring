package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article,Long> {

    @RestResource(path="different")
    List<Article> findByFournisseurIdOrderByPrixAsc(@Param("fid") Long id);

    Optional<Article> findByRef(String ref);
    boolean existsByRef(String ref);
    List<Article> findAllByOrderByRef();
}
