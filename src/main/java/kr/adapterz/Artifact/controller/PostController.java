package kr.adapterz.Artifact.controller;


import jakarta.validation.Valid;
import kr.adapterz.Artifact.dto.post.*;
import kr.adapterz.Artifact.entity.Post;
import kr.adapterz.Artifact.response.ApiResponse;
import kr.adapterz.Artifact.service.PostLikeService;
import kr.adapterz.Artifact.service.PostQueryService;
import kr.adapterz.Artifact.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static kr.adapterz.Artifact.response.code.SuccessCode.*;

/**
 * 게시글관련 API의 Controller
 * 게시글의 생성/조회/수정/삭제 규칙은 PostService가 처리
 * 목록과 상세 응답 조립은 PostQueryService가 처리
 * +게시글 좋아요부분 추가
 */
@RestController
public class PostController {
    private final PostService postService;
    private final PostLikeService postLikeService;
    private final PostQueryService postQueryService;

    public PostController(PostService postService, PostLikeService postLikeService, PostQueryService postQueryService) {
        this.postService = postService;
        this.postLikeService = postLikeService;
        this.postQueryService = postQueryService;
    }

    // 게시글 작성 API: POST /posts
    // 사용자 번호는 검증된 JWT에서 받고, body에서는 제목/본문/이미지를 받습니다.
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/posts")
    public ApiResponse<PostCreateResponseDto> createPost(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody PostCreateRequestDto request
    ) {
        // Service가 로그인 여부를 확인하고 게시글을 저장합니다.
        Post createdPost = postService.createPost(userId, request);

        // 저장된 Post를 외부에 보여 줄 응답 DTO로 변환합니다.
        return ApiResponse.of(
                POST_ADD_SUCCESS,
                new PostCreateResponseDto(createdPost)
        );
    }


    //게시글 목록 API: GET /posts?page=1
    //@RequestParam은 URL 뒤의 page 값을 받으며, 생략하면 1을 사용합니다.
    @GetMapping("/posts")
    public ApiResponse<List<PostListResponseDto>> getPosts(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ApiResponse.of(POST_LIST_SUCCESS, postQueryService.getPosts(userId, page));
    }

    //게시글 상세 API: GET /posts/{postId}
    @GetMapping("/posts/{postId}")
    public ApiResponse<PostDetailResponseDto> getPost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long postId
    ) {
        return ApiResponse.of(POST_DETAIL_SUCCESS, postQueryService.getPost(userId, postId));
    }
    /** 여기서부터는 좋아요 기능 관련**/
    //게시글 좋아요 토글 API: 안 눌렀으면 좋아요, 이미 눌렀으면 좋아요 취소
    @PostMapping("/posts/{postId}/likes")
    public ApiResponse<PostLikeResponseDto> togglePostLike(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long postId
    ) {
        return ApiResponse.of(POST_LIKE_TOGGLE_SUCCESS, postLikeService.togglePostLike(userId, postId));
    }


    //게시글 수정 API: PATCH /posts/{postId} PATCH이므로 body에서 전달한 필드만 변경
    @PatchMapping("/posts/{postId}")
    public ApiResponse<PostUpdateResponseDto> updatePost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long postId,
            @Valid @RequestBody PostUpdateRequestDto request
    ) {
        // Service가 로그인, 게시글 존재 여부, 작성자 권한, 빈 문자열을 차례로 검사합니다.
        Post post = postService.updatePost(postId, userId, request);
        return ApiResponse.of(POST_UPDATE_SUCCESS, new PostUpdateResponseDto(post));
    }



    //게시글 삭제 API: DELETE /posts/{postId} */
    @DeleteMapping("/posts/{postId}")
    public ApiResponse<Void> deletePost(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long postId
    ) {
        // 작성자 확인 후 게시글과 그 아래 댓글을 함께 삭제합니다.
        postService.deletePost(postId, userId);
        return ApiResponse.of(POST_DELETE_SUCCESS, null);
    }

}
