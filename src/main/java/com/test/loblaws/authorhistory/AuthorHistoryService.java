package com.test.loblaws.authorhistory;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthorHistoryService {
    private  RestClient restClient ;

    public AuthorHistoryService(RestClient.Builder builder){
        this.restClient = builder.baseUrl("https://jsonmock.hackerrank.com/api").build();
    }

    public List<String> getAuthorHistory(String authorName){
        if(authorName == null || authorName.isBlank())
            throw new IllegalArgumentException("Author name is mandatory");

        List<String> history = new ArrayList<>();

        //Step1 Retrieve author article info
        JsonNode authorArticleInfo = restClient.get().uri(uriBuilder ->
                        uriBuilder.path("/article_users").
                                queryParam("username", authorName).build()).
                retrieve().body(JsonNode.class);
        if(authorArticleInfo == null)
            return history;
        JsonNode authorArticleData = authorArticleInfo.path("data");
        if(authorArticleData !=null){
            String about = authorArticleData.path("about").asText("");
            if(!about.isBlank()){
                history.add(about);
            }
        }

        //Step2 Fetch the titles for the first page
        JsonNode firstPage = getAuthorTitlesPage(authorName, 1);

        populateTitlesForPage(firstPage, history);

        //Step3 Determine total number of pages
        int totalPages = firstPage.path("total_pages").asInt();

        //Step4 Fetch titles for the remaining pages
        for(int pageNum =2 ; pageNum <= totalPages; pageNum++){
            JsonNode authorTitlesPage = getAuthorTitlesPage(authorName, pageNum);
            if(authorTitlesPage != null){
                populateTitlesForPage(authorTitlesPage, history);
            }
        }

        return history;
    }

    private void populateTitlesForPage(JsonNode firstPage, List<String> history) {
        JsonNode authorTitleData = firstPage.path("data");
        if(authorTitleData == null)
            return;

        if(authorTitleData.isArray()){
            for(JsonNode author : authorTitleData){
                String title = author.path("title").asText("");
                if(title.isBlank()){
                    title = author.path("story_title").asText("");
                }
                if(!title.isBlank()){
                    history.add(title);
                }
            }
        }
    }

    private JsonNode getAuthorTitlesPage(String authorName, int pageNum) {
        return restClient.get().uri(uriBuilder -> uriBuilder.path("/articles").
                queryParam("author",authorName).queryParam("page",pageNum).build()).
                retrieve().body(JsonNode.class);
    }
}
