package com.example.plantmarket.Entities;

import lombok.Data;

@Data
public class CommentContentJsonInCache {
    String id;
    String content;
    String userAvatorSrc;
    String userName;
    String createdTime;
    String likeCount;
    String subCommentCount;

    String parentId;
}
