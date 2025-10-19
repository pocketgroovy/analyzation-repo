package jp.cloudcasting.bijin.portal.dto.enterprise;

import java.io.Serializable;
import java.sql.Timestamp;
import lombok.Data;
import lombok.ToString;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
@ToString
public class EnterpriseTagsDto {

    private int id;
    private long createdBy;
    private String label;
    private String memo;
    private int castCount;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}