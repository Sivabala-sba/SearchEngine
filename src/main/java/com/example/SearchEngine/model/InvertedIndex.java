package com.example.SearchEngine.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inverted_index")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvertedIndex {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "term_id")
    private Term term;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private Document document;

    private Integer termFrequency;

    private Double tf;

    private Double idf;

    private Double tfIdf;
}
