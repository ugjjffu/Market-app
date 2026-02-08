package com.example.plantmarket.Entities;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class FirstLevelReview implements Serializable {
    String firstLevelReview;
    List<String> subCommentList;

    String countOfAllSubComment;
    public FirstLevelReview(){}
    FirstLevelReview(List<String> subCommentList,String comment){
        this.firstLevelReview=comment;
        this.subCommentList=subCommentList;
    }
}
