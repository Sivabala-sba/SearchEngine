package com.example.SearchEngine.search;

import com.example.SearchEngine.indexer.IndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/index")
@RequiredArgsConstructor
public class IndexController {

    private final IndexService indexService;

    @PostMapping("/all")
    public String indexAll() {

        indexService.indexAllDocuments();

        return "Indexing started";
    }
}