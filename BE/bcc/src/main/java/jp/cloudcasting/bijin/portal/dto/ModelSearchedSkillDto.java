package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.portal.dto.ProductionLogoDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class ModelSearchedSkillDto {
    private long userId;
    private String name;
    private String profileCode;
    private String bmsImageHash1;
    private long skillGenreId;
    private String skillGenreName;
    private String skillTitle;
    private String skillDetail;
    private String referencePrice;
    private ProductionLogoDto logo;

    public ModelSearchedSkillDto(ModelSearchedSkill entity) {
        this.userId = entity.getUserId();
        this.name = entity.getName();
        this.profileCode = entity.getProfileCode();
        this.bmsImageHash1 = entity.getBmsImageHash1();
        this.skillGenreId = entity.getSkillGenreId();
        this.skillGenreName = entity.getSkillGenreName();
        this.skillTitle = entity.getSkillTitle();
        this.skillDetail = entity.getSkillDetail();
        this.referencePrice = entity.getReferencePrice();
    }
}
