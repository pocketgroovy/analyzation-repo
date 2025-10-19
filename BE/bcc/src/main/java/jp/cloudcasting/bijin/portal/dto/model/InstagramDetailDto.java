package jp.cloudcasting.bijin.portal.dto.model;

import jp.cloudcasting.bijin.common.entity.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 支払い明細 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class InstagramDetailDto {
    private long id;
    private long version;
    private String instagramName;
    private Integer instagramFollowerCount;

    public InstagramDetailDto(Model model) {
        this(
                model.getUserId(),
                model.getUser().getVersion(),
                model.getSns() != null ? model.getSns().getInstagramAccountName() : null,
                model.getInstagramFollowerCount()
        );
    }
}
