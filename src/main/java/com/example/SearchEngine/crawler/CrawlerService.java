package com.example.SearchEngine.crawler;

import com.example.SearchEngine.model.*;
import com.example.SearchEngine.repository.*;
import lombok.RequiredArgsConstructor;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CrawlerService {

    private final CrawlQueueRepository queueRepository;
    private final DocumentRepository documentRepository;
    private final HtmlFetcher htmlFetcher;

    @Scheduled(fixedDelay = 5000)
    public void crawlNext() {

        queueRepository.findFirstByStatusOrderByPriorityAsc(QueueStatus.WAITING)
                .ifPresent(queueItem -> {

                    try {
                        queueItem.setStatus(QueueStatus.PROCESSING);
                        queueRepository.save(queueItem);

                        Connection.Response response = htmlFetcher.fetch(queueItem.getUrl());

                        String html = response.body();
                        String title = Jsoup.parse(html).title();
                        String text = Jsoup.parse(html).text();

                        Document document = Document.builder()
                                .url(queueItem.getUrl())
                                .title(title)
                                .rawHtml(html)
                                .cleanedText(text)
                                .domain(extractDomain(queueItem.getUrl()))
                                .crawlStatus(CrawlStatus.CRAWLED)
                                .httpStatus(response.statusCode())
                                .lastCrawled(LocalDateTime.now())
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                        documentRepository.save(document);

                        queueItem.setStatus(QueueStatus.DONE);
                        queueRepository.save(queueItem);

                        System.out.println("Crawled: " + queueItem.getUrl());

                    } catch (Exception e) {

                        queueItem.setStatus(QueueStatus.FAILED);
                        queueRepository.save(queueItem);

                        System.out.println("Failed: " + queueItem.getUrl());
                    }
                });
    }

    private String extractDomain(String url) {
        return url.replaceFirst("https?://(www\\.)?", "")
                .split("/")[0];
    }
}
