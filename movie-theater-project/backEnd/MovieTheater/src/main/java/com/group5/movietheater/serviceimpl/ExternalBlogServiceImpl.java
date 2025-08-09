package com.group5.movietheater.serviceimpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.group5.movietheater.dto.response.ExternalBlogResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ExternalBlogService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j // Add logging support
public class ExternalBlogServiceImpl implements ExternalBlogService {
    @Value("${newsapi.key}")
    private String newsApiKey;

    private static final String NEWS_API_URL = "https://newsapi.org/v2/everything";
    private static final int MAX_PAGE_SIZE = 100;
    private static final String DEFAULT_SORT = "publishedAt";
    private static final String DEFAULT_LANGUAGE = "en"; // Changed from "vi" to "en"
    private static final int MIN_PAGE = 1;
    private static final int MIN_SIZE = 1;

    @Override
    public ResponseObject fetchMovieBlogs(String query, int page, int size) {
        // Fix: Avoid reassigning parameters - use local variables instead
        int validatedPage = validatePage(page);
        int validatedSize = validateSize(size);

        RestTemplate restTemplate = new RestTemplate();

        try {
            String url = buildApiUrl(query, validatedPage, validatedSize);

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (responseBody == null || !responseBody.containsKey("articles")) {
                return createSuccessResponse("No articles found",
                        createEmptyPagination(validatedPage, validatedSize));
            }

            List<Map<String, Object>> articles = (List<Map<String, Object>>) responseBody.get("articles");
            List<ExternalBlogResponse> result = convertArticlesToResponse(articles);

            int totalResults = (int) responseBody.getOrDefault("totalResults", 0);

            Map<String, Object> paginationData = createPaginationData(
                    result, totalResults, validatedPage, validatedSize);

            return createSuccessResponse("Articles fetched successfully", paginationData);

        } catch (Exception e) {
            if (log.isErrorEnabled()) {
                log.error("Error fetching articles from News API: {}", e.getMessage(), e);
            }
            // Fix: Use logger instead of printStackTrace
            return createErrorResponse("Error fetching articles: " + e.getMessage(),
                    validatedPage, validatedSize);
        }
    }

    /**
     * Validate and normalize page parameter
     * Fixes: AvoidReassigningParameters
     */
    private int validatePage(int page) {
        return Math.max(MIN_PAGE, page);
    }

    /**
     * Validate and normalize size parameter
     * Fixes: AvoidReassigningParameters
     */
    private int validateSize(int size) {
        return Math.max(MIN_SIZE, Math.min(size, MAX_PAGE_SIZE));
    }

    /**
     * Build the API URL with all necessary parameters
     */
    private String buildApiUrl(String query, int page, int size) {
        return UriComponentsBuilder.fromHttpUrl(NEWS_API_URL)
                .queryParam("q", query)
                .queryParam("language", DEFAULT_LANGUAGE)
                .queryParam("sortBy", DEFAULT_SORT)
                .queryParam("pageSize", size)
                .queryParam("page", page)
                .queryParam("apiKey", newsApiKey)
                // Added domains parameter to focus on movie-related sites
                .queryParam("domains", "variety.com,hollywoodreporter.com,imdb.com,rottentomatoes.com")
                .build()
                .toUriString();
    }

    /**
     * Create pagination data map
     */
    private Map<String, Object> createPaginationData(List<ExternalBlogResponse> result,
                                                     int totalResults, int page, int size) {
        return Map.of(
                "data", result,
                "total", totalResults,
                "page", page,
                "size", size,
                "totalPages", calculateTotalPages(totalResults, size));
    }

    /**
     * Create success response
     */
    private ResponseObject createSuccessResponse(String message, Object data) {
        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Create error response
     */
    private ResponseObject createErrorResponse(String message, int page, int size) {
        return ResponseObject.builder()
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message(message)
                .data(createEmptyPagination(page, size))
                .build();
    }

    private List<ExternalBlogResponse> convertArticlesToResponse(List<Map<String, Object>> articles) {
        List<ExternalBlogResponse> result = new ArrayList<>();
        for (Map<String, Object> article : articles) {
            Map<String, Object> source = (Map<String, Object>) article.get("source");
            result.add(new ExternalBlogResponse(
                    (String) article.get("title"),
                    (String) article.get("description"),
                    (String) article.get("url"),
                    (String) article.get("urlToImage"),
                    (String) article.get("publishedAt"),
                    source != null ? (String) source.get("name") : null));
        }
        return result;
    }

    private int calculateTotalPages(int totalResults, int size) {
        return (int) Math.ceil((double) totalResults / size);
    }

    private Map<String, Object> createEmptyPagination(int page, int size) {
        return Map.of("data", new ArrayList<>(), "total", 0, "page", page, "size", size, "totalPages", 0);
    }
}