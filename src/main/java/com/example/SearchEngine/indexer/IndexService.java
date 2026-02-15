package com.example.SearchEngine.indexer;

import com.example.SearchEngine.model.*;
import com.example.SearchEngine.processor.TextProcessor;
import com.example.SearchEngine.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class IndexService {

    private final DocumentRepository documentRepository;
    private final TermRepository termRepository;
    private final InvertedIndexRepository indexRepository;
    private final TextProcessor textProcessor;

    @Transactional
    public void indexAllDocuments() {

        List<Document> documents = documentRepository.findAll();

        for (Document doc : documents) {
            indexDocument(doc);
        }

        System.out.println("Indexing completed.");
    }

    @Transactional
    public void indexDocument(Document document) {

        List<String> tokens =
                textProcessor.process(document.getCleanedText());

        Map<String, Integer> freqMap = new HashMap<>();

        for (String token : tokens) {
            freqMap.put(token,
                    freqMap.getOrDefault(token, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : freqMap.entrySet()) {

            String word = entry.getKey();
            int freq = entry.getValue();

            Term term = termRepository.findByTerm(word)
                    .orElseGet(() -> createTerm(word));

            if (indexRepository.existsByTermAndDocument(term, document))
                continue;

            InvertedIndex index = InvertedIndex.builder()
                    .term(term)
                    .document(document)
                    .termFrequency(freq)
                    .tf(Math.log(1 + freq))
                    .build();

            indexRepository.save(index);

            term.setDocumentFrequency(
                    term.getDocumentFrequency() + 1);

            termRepository.save(term);
        }
    }

    private Term createTerm(String word) {

        Term term = Term.builder()
                .term(word)
                .documentFrequency(0)
                .build();

        return termRepository.save(term);
    }
}