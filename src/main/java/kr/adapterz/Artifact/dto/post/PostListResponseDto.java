package kr.adapterz.Artifact.dto.post;

import kr.adapterz.Artifact.entity.Post;

import java.time.LocalDateTime;

/** 목록 화면에 필요한 값만 모은 응답 DTO. */
public class PostListResponseDto {
    private final Long postId;
    private final String title;
    private final String nickname;
    private final LocalDateTime createdAt;
    private final Long likesCount;
    private final Long commentsCount;
    private final Long viewsCount;

    private PostListResponseDto(Post post, String nickname, Long commentsCount) {
        this.postId = post.getId();
        this.title = post.getTitle();
        this.nickname = nickname;
        this.createdAt = post.getCreatedAt();
        this.likesCount = Long.valueOf(post.getLikesCount());
        this.commentsCount = commentsCount;
        this.viewsCount = Long.valueOf(post.getViewsCount());
    }

    public static PostListResponseDto from(Post post, String nickname, long commentsCount) {
        return new PostListResponseDto(post, nickname, commentsCount);
    }

    public Long getPostId() { return postId; }
    public String getTitle() { return title; }
    public String getNickname() { return nickname; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Long getLikesCount() { return likesCount; }
    public Long getCommentsCount() { return commentsCount; }
    public Long getViewsCount() { return viewsCount; }
}
