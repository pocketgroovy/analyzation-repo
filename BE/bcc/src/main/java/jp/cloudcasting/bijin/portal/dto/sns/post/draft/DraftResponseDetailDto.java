package jp.cloudcasting.bijin.portal.dto.sns.post.draft;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DraftResponseDetailDto {
    private Long snsPostDraftId;
    private Long jobId;
    private Long modelId;
    private String caption;
    private String note;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private String editRequest;
    private LocalDateTime requestStartTime;
    private LocalDateTime requestEndTime;
    private LocalDateTime repliedAt;
    private String videoUrl;
    private Boolean videoType;
    private String img1;
    private String img2;
    private String img3;
    private String img4;
    private String img5;
    private String img6;
    private String img7;
    private String img8;
    private String img9;
    private String img10;
    private Byte userType;

    private boolean view;
}
