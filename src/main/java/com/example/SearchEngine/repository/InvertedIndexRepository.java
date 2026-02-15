package com.example.SearchEngine.repository;

import com.example.SearchEngine.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvertedIndexRepository
        extends JpaRepository<InvertedIndex, Long> {

    List<InvertedIndex> findByTerm_Term(String term);

    boolean existsByTermAndDocument(Term term, Document document);
}
