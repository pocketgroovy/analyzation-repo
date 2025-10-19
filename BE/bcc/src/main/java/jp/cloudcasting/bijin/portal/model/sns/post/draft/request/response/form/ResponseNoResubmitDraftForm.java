package jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form;

import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
@SuperBuilder
public class ResponseNoResubmitDraftForm extends BaseResponseDraftForm {

    @NotBlank
    private String contentEditRequest;
}
