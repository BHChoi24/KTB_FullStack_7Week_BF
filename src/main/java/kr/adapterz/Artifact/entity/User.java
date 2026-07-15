package kr.adapterz.Artifact.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.LocalDateTime;

// 데이터베이스 테이블과 1:1로 매핑되어 데이터를 객체 형태로 표현하는 자바 클래스
@Entity
@Table(
        name = "users",
        indexes = {
                @Index(
                        name = "idx_users_nickname",
                        columnList = "nickname"
                )
        }
)
@Getter // 자동으로 .get메서드
public class User extends BaseTimeEntity {
    //@Id를 사용하는 이유는 엔티티를 고유하게 구분해 JPA가 저장, 수정, 삭제와 같은 데이터 처리를 정확하게 할 수 있도록 하기 위해서
    //@GeneratedValue 기본 키 값을 자동으로 생성하도록 JPA에 지시하는 어노테이션
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//자동으로 증가 -> 생정자에 id따로 넣을필요가 없어짐
    @Column(name = "user_id")
    private Long id;              // 회원의 고유 식별 번호 (저장소에서 자동 발급)
    @Column(nullable = false)
    private String email;         // 로그인 시 식별자로 사용하는 이메일 주소
    @Column(nullable = false)
    @Getter(AccessLevel.NONE)
    private String password;      // 인증을 위한 비밀번호 (현재 평문 저장)
    @Column(nullable = false, length = 10)
    private String nickname;
    @Column(name = "profile_image", length = 500)// 게시글이나 댓글 작성 시 노출되는 사용자 닉네임
    private String profileImage;  // 사용자 이미지
    // 탈퇴한 회원 정보 표시
    @Column(name = "deleted_at", columnDefinition = "DATETIME")
    private LocalDateTime deletedAt;

    // @OneToMany을 통해 양방향, mappedBy로 읽기권한만 주기
    // 예제를 따라했는데 나중에 확인해보기
    // @OneToMany(mappedBy = "user") //양뱡향인데 좀 더 조사해보기
    // private List<Post> posts = new ArrayList<>();


    // JPA가 DB 조회 결과로 객체를 만들기 위해 필요한 생성자, User 기본값 오버로딩
    // 자동으로 채워준다는게 조금 어려운것 같음, 어느부분이 자동인지 헷갈림
    protected User(){
    }

    // 회원가입용 생성자
    // 기존에 id를 null로 받았는데 부여를 DB가 하니까 빼주기
    public User(String email, String password, String nickname, String profileImage) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
        this.profileImage = profileImage;
    }

    // 회원정보 수정 이름과 이미지
    public void updateProfile(String nickname, String profileImage) {
        this.nickname = nickname;
        this.profileImage = profileImage;
    }

    //비밀번호 수정
    public void updatePassword(String password) {
        this.password = password;
    }

    // 현재는 기존 DB 확인을 위해 평문 비교를 유지하되, 비교 책임은 엔티티 내부에 둡니다.
    public boolean matchesPassword(String rawPassword) {
        return this.password.equals(rawPassword);
    }

    // 회원 탈퇴 시 실제 row를 삭제하지 않고 탈퇴 시각 넘겨서 기록
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    //삭제 판단
    public boolean isDeleted() {
        return this.deletedAt != null;
        /*
         * deleted_at == null
         * -> 정상 회원
         * deleted_at != null
         * -> 탈퇴 회원
         */
    }
}
