package jp.cloudcasting.bijin.portal.model.sns.post.report.response;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SnsPostReportCsv implements Serializable {
    private String offerId;
    private String offerName;
    private String clientName;
    private String castName;
    private String profileCode;
    private String postUrl;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submittedAt;
}
