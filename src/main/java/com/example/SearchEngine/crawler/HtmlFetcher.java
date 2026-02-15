package com.example.SearchEngine.crawler;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

@Component
public class HtmlFetcher {

    public Connection.Response fetch(String url) throws Exception {
        return Jsoup.connect(url)
                .userAgent("SearchEngineBot/1.0")
                .timeout(10000)
                .ignoreHttpErrors(true)
                .execute();
    }
}
