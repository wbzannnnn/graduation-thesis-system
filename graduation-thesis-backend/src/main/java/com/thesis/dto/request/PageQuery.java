package com.thesis.dto.request;

public class PageQuery {
    private int page = 1;
    private int size = 10;
    private String sortField;
    private String sortDirection = "DESC";

    // Getters and Setters
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public String getSortField() { return sortField; }
    public void setSortField(String sortField) { this.sortField = sortField; }

    public String getSortDirection() { return sortDirection; }
    public void setSortDirection(String sortDirection) { this.sortDirection = sortDirection; }

    // 计算offset
    public int getOffset() {
        return (page - 1) * size;
    }
}