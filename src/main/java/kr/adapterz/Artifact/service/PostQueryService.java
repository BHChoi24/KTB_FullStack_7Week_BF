package kr.adapterz.Artifact.service;

import kr.adapterz.Artifact.dto.comment.CommentResponseDto;
import kr.adapterz.Artifact.dto.post.PostDetailResponseDto;
import kr.adapterz.Artifact.dto.post.PostListResponseDto;
import kr.adapterz.Artifact.entity.Comment;
import kr.adapterz.Artifact.entity.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** 게시글 조회 결과에 작성자, 댓글, 좋아요 정보를 조립하는 조회 전용 서비스입니다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostQueryService {
    private static final int POST_PAGE_SIZE = 10;

    private final PostService postService;
    private final CommentService commentService;
    private final UserService userService;
    private final PostLikeService postLikeService;

    public List<PostListResponseDto> getPosts(Long userId, int page) {
        userService.requireAuthenticated(userId);

        List<Post> posts = postService.findPage(page, POST_PAGE_SIZE);
        Set<Long> userIds = posts.stream()
                .map(Post::getUserId)
                .collect(Collectors.toSet());
        Map<Long, String> nicknameMap = userService.findNicknameMapByIds(userIds);

        List<Long> postIds = posts.stream()
                .map(Post::getId)
                .toList();
        Map<Long, Long> commentCountMap = commentService.countMapByPostIds(postIds);

        return posts.stream()
                .map(post -> PostListResponseDto.from(
                        post,
                        nicknameMap.get(post.getUserId()),
                        commentCountMap.getOrDefault(post.getId(), 0L)
                ))
                .toList();
    }

    @Transactional
    public PostDetailResponseDto getPost(Long userId, Long postId) {
        userService.requireAuthenticated(userId);

        Post post = postService.findByIdAndIncreaseView(postId);
        List<Comment> comments = commentService.findByPostId(postId);

        Set<Long> commentUserIds = comments.stream()
                .map(Comment::getUserId)
                .collect(Collectors.toSet());
        Map<Long, String> nicknameMap = userService.findNicknameMapByIds(commentUserIds);

        List<CommentResponseDto> commentResponses = comments.stream()
                .map(comment -> CommentResponseDto.from(
                        comment,
                        nicknameMap.get(comment.getUserId())
                ))
                .toList();

        return PostDetailResponseDto.builder()
                .postId(post.getId())
                .userId(post.getUserId())
                .title(post.getTitle())
                .content(post.getContent())
                .nickname(userService.findDisplayNicknameById(post.getUserId()))
                .createdAt(post.getCreatedAt())
                .imageUrl(post.getImageUrl())
                .likesCount(post.getLikesCount())
                .commentsCount((long) commentResponses.size())
                .viewsCount(post.getViewsCount())
                .liked(postLikeService.isLiked(userId, postId))
                .comments(commentResponses)
                .build();
    }
}
