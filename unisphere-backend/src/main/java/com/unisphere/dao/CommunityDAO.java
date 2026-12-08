package com.unisphere.dao;

import com.unisphere.model.community.CommunityPost;
import com.unisphere.model.community.CommunityReply;

import java.util.List;
import java.util.Optional;

public interface CommunityDAO {

    List<CommunityPost> findAllPosts(String category, String query);

    Optional<CommunityPost> findPostById(int id);

    List<CommunityReply> findRepliesByPostId(int postId);

    CommunityPost createPost(CommunityPost post);

    CommunityReply createReply(int postId, int authorId, String content);

    int toggleVote(int postId, int studentId);

    boolean markResolved(int postId, int authorId, boolean resolved);

    boolean deletePost(int id);
}
