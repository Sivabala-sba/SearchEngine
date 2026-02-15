package com.example.SearchEngine.processor;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

@Component
public class StopWordsLoader {

    private final Set<String> stopWords = new HashSet<>();

    @PostConstruct
    public void load() {

        try (
                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(
                                getClass().getResourceAsStream("/stopwords.txt")))
        ) {

            String line;

            while ((line = reader.readLine()) != null) {
                stopWords.add(line.trim());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load stopwords", e);
        }
    }

    public boolean isStopWord(String word) {
        return stopWords.contains(word);
    }
}
