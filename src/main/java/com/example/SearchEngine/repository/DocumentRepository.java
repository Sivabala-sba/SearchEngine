package com.example.SearchEngine.repository;

import com.example.SearchEngine.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    Optional<Document> findByUrl(String url);
}
