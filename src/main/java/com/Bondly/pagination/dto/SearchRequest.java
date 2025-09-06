package com.Bondly.pagination.dto;

import lombok.Data;

@Data
public class SearchRequest {
    private String query;
    private String sortBy = "createdAt";
    private String sortDirection = "DESC";
    private int page = 0;
    private int size = 10;
}