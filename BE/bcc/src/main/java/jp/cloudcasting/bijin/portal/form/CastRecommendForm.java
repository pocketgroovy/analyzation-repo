package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.*;
import java.util.Date;
import java.time.LocalDateTime;

/**
 * クライアント登録フォーム
 */
@Data
@ToString
public class CastRecommendForm {

    @NotNull
    private Long jobId;

    @NotNull
    private Long modelId;

    @Length(max = 1000, message = "稼動機関コメントは長すぎ")
    private String workTimeComment;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date workStartTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date workEndTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date contractStartTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date contractEndTime;

    @Length(max = 1000, message = "稼動機関コメントは長すぎ")
    private String contractPeriodComment;

    @Min(0)
    private Integer wageProposal;

    @Length(max = 1000, message = "稼動機関コメントは長すぎ")
    private String wageProposalComment;
    @Length(max = 1000, message = "「その他（留意事項など）」項目は長すぎ")
    private String others;
    private MultipartFile image1;
    private MultipartFile image2;
    @Length(max = 1000, message = "回答１は長すぎ")
    private String answer1;
    @Length(max = 1000, message = "回答２は長すぎ")
    private String answer2;
    @Length(max = 1000, message = "回答３は長すぎ")
    private String answer3;
    @Length(max = 1000, message = "回答４は長すぎ")
    private String answer4;
    @Length(max = 1000, message = "回答５は長すぎ")
    private String answer5;
    private MultipartFile video;

    @Length(max = 2000, message = "自己紹介は長すぎ")
    @NotEmpty
    @NotBlank
    private String myAppeal;

    private String videoUrl;

}
