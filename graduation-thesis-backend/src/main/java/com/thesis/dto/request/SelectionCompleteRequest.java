package com.thesis.dto.request;

public class SelectionCompleteRequest {private Integer score;
    private String comment;
    private Integer finalizedBy;

    // Getters and Setters
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Integer getFinalizedBy() { return finalizedBy; }
    public void setFinalizedBy(Integer finalizedBy) { this.finalizedBy = finalizedBy; }
}
