package com.example.SearchEngine.processor;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class TextProcessor {

    private final StopWordsLoader stopWordsLoader;

    private static final Pattern CLEAN_PATTERN =
            Pattern.compile("[^a-zA-Z0-9 ]");

    public List<String> process(String text) {

        if (text == null) return List.of();

        text = text.toLowerCase();

        text = CLEAN_PATTERN.matcher(text).replaceAll(" ");

        String[] parts = text.split("\\s+");

        List<String> tokens = new ArrayList<>();

        for (String part : parts) {

            if (part.length() < 2) continue;

            if (stopWordsLoader.isStopWord(part)) continue;

            tokens.add(part);
        }

        return tokens;
    }
}