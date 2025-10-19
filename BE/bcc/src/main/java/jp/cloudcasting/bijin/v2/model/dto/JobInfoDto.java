package jp.cloudcasting.bijin.v2.model.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JobInfoDto {

    private Long jobId;
    private Byte jobType;
    private String jobName;
    private String clientName;
    private Byte clientTypeId;
    private String email;
    List<CastInfoDto> casts;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;

    @Data
    public static class CastInfoDto {

        private Long modelId;
        private String modelName;
        private String profileCode;
    }
}
