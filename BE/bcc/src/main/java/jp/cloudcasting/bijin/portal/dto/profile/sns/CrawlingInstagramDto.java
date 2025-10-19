package jp.cloudcasting.bijin.portal.dto.profile.sns;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CrawlingInstagramDto {
    private Integer followerCount;
    private Double engRate;
}
