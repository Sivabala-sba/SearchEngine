package com.example.SearchEngine.repository;

import com.example.SearchEngine.model.CrawlQueue;
import com.example.SearchEngine.model.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CrawlQueueRepository extends JpaRepository<CrawlQueue, Long> {

    Optional<CrawlQueue> findFirstByStatusOrderByPriorityAsc(QueueStatus status);
}
