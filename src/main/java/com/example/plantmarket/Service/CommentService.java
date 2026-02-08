package com.example.plantmarket.Service;

import com.example.plantmarket.Entities.Comment;
import com.example.plantmarket.Entities.FirstLevelReview;

import java.util.ArrayList;
import java.util.List;

public interface CommentService {
    public void send(String id,String content,String type,String rootId,String parentId,String imgIds,String avatorSrc,String alia);

    public List<Comment> getCommentsByRootId(String commentType, String rootId);
}
