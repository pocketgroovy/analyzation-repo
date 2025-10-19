package jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.cloudcasting.bijin.common.exception.BCCException;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Objects;

import static jp.cloudcasting.bijin.portal.Constants.User.Role;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(callSuper = true)
@SuperBuilder
public abstract class BaseResponseDraftForm {

    @NotNull
    private Long draftId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime requestStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime requestEndTime;

    public void validateForm(HttpServletRequest request) {

        if (request.isUserInRole(Role.CLIENT)) {
            if (Objects.isNull(this.requestStartTime) && Objects.isNull(this.requestEndTime)) {
                throw new BCCException("Request time no data");
            }
        }
    }
}
