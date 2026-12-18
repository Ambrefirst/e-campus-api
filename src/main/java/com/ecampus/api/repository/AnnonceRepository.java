package com.ecampus.api.repository;

import com.ecampus.api.entity.Annonce;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnonceRepository extends JpaRepository<Annonce, Integer> {
    List<Annonce> findByPublieeTrueOrderByDatePublicationDesc();
    List<Annonce> findAllByOrderByDatePublicationDesc();
}
