package com.thesis.dto.common;

import java.util.List;

public class PageResponse<T> {
    private int currentPage;
    private int pageSize;
    private long total;
    private int pages;
    private List<T> data;

    public PageResponse() {
    }

    public PageResponse(int currentPage, int pageSize, long total, int pages, List<T> data) {
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.total = total;
        this.pages = pages;
        this.data = data;
    }

    // Getters and Setters
    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public int getPages() { return pages; }
    public void setPages(int pages) { this.pages = pages; }

    public List<T> getData() { return data; }
    public void setData(List<T> data) { this.data = data; }
}
