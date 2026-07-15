package kr.adapterz.Artifact.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static kr.adapterz.Artifact.response.code.ValidationMessage.NICKNAME_EMPTY;
import static kr.adapterz.Artifact.response.code.ValidationMessage.NICKNAME_INVALID;

public class UserProfileUpdateRequestDto {
    @NotBlank(message = NICKNAME_EMPTY)
    @Pattern(regexp = "^\\S+$", message = NICKNAME_INVALID)
    @Size(max = 10, message = NICKNAME_INVALID)
    private String nickname;

    private String profileImage;

    public String getNickname() { return nickname; }
    public String getProfileImage() { return profileImage; }
}
