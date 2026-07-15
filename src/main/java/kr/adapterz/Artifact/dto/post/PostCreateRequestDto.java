package kr.adapterz.Artifact.dto.post;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static kr.adapterz.Artifact.response.code.ValidationMessage.*;

@Getter
@NoArgsConstructor
public class PostCreateRequestDto {

    // 작성자 번호는 body가 아니라 검증된 JWT에서 받습니다.
    @NotBlank(message = TITLE_EMPTY)
    @Size(max = 26, message = TITLE_INVALID)
    private String title;

    @NotBlank(message = CONTENT_EMPTY)
    private String content;

    private String imageUrl;
}
