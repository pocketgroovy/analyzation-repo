package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.CCJobTemplate;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CCJobTemplateDto {
    private long id;
    private long jobTemplateId;

    public CCJobTemplateDto(CCJobTemplate jobTemplate) {
        this(
                jobTemplate.getId(),
                jobTemplate.getJobTemplateId()
        );
    }
}