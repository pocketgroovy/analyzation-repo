package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AdminBranchDto extends BranchDto {

    private String fullWidthKana;
}
