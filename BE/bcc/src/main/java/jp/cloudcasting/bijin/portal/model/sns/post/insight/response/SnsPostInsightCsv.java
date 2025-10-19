package jp.cloudcasting.bijin.portal.model.sns.post.insight.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SnsPostInsightCsv {
    private String offerId;
    private String offerName;
    private String clientName;
    private String castName;
    private String profileCode;
    private String postUrl;
    private String img1;
    private String img2;
    private String img3;
    private String img4;
    private String img5;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submittedAt;
}
