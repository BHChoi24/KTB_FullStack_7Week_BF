package kr.adapterz.Artifact.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(
        name = "posts",
        indexes = {
                @Index(
                        name = "idx_posts_created_at_post_id",
                        columnList = "created_at, post_id"
                ),
                @Index(
                        name = "idx_posts_user_id",
                        columnList = "user_id"
                )
        }
)
@Getter
public class Post extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)// 자동증가
    @Column(name = "post_id")
    private Long id;             // 게시글의 고유 식별 번호

    //외래키 매핑 다대일
    //적으면서 복습->다대일 관계에서 외래키는 N쪽, 외래키 가진쪽이 연관관계 주인
    // 게시글을 작성한 회원의 고유 식별자 (작성자 검증 시 활용)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    //이전 private Long userId;->객체지향적이지 않은 방식 ,수정하면서 아래 생성자도 수정하기

    @Column(nullable = false, length = 26)
    private String title;

    // ERD에서 타입 TEXT사용, columnDefinition = "TEXT"
    @Column(nullable = false, columnDefinition = "TEXT")   // 게시글 내용
    private String content;

    @Column( length = 500)
    private String imageUrl;    // 게시글 첨부 이미지 URL (선택 사항)

    private Long likesCount;
    private Long viewsCount;      // 게시글 조회수 카운터

    //게시글에 들어가야할 것들
    public Post(User user, String title, String content, String imageUrl) {
        this.user = user;
        this.title = title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.likesCount = 0L;
        this.viewsCount = 0L; // 초기 생성 시 조회수는 0으로 기본 설정
    }
    //JPA 사용객체
    protected Post() {}

    //게시물 작성
    //Post.user.getId 짧게 만들기 -> 게시글의 유저id
    public Long getUserId() {
        return user.getId();
    }

    //게시글 조회할때마다 1증가
    public void increaseViewsCount() {
        this.viewsCount++;
    }

    // 좋아요가 성공적으로 저장됐을 때만 호출합니다.
    public void increaseLikesCount() {
        this.likesCount++;
    }

    // 좋아요 취소가 성공했을 때만 호출합니다.
    public void decreaseLikesCount() {
        if (this.likesCount > 0) {
            this.likesCount--;
        }
    }

    //게시글 수정로직(제목, 내용, 이미지)
    public void update(String title, String content, String imageUrl) {
        // PATCH는 전달된 값만 변경, null인 필드는 기존 값을 유지하기
        if (title != null) this.title = title;
        if (content != null) this.content = content;
        if (imageUrl != null) this.imageUrl = imageUrl;
    }
}
