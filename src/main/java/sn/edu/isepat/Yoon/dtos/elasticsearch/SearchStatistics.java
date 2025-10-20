package sn.edu.isepat.Yoon.dtos.elasticsearch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchStatistics {

    private Long totalArticles;

    private Long indexedArticles;

    private Map<Integer, Long> articlesByLevel;

    private Long articlesWithContent;

    private Long articlesWithKeywords;

    private LocalDateTime lastIndexUpdate;

    private Map<String, Long> articlesByDomain;

    private Double averageContentLength;

    private Long totalSearches;

    private Map<String, Long> topSearchTerms;
}
