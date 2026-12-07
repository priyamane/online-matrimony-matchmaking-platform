package com.matrimonyproject.project.dto;

import java.util.List;

public class SearchResult {
    private List<ProfileResponse> results;
    private long total;
    private int page;
    private int size;

    public List<ProfileResponse> getResults() {
        return results;
    }

    public void setResults(List<ProfileResponse> results) {
        this.results = results;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
