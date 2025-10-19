package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Notice;
import jp.cloudcasting.bijin.common.entity.OfferForCast;
import jp.cloudcasting.bijin.common.entity.JobForTodo;
import jp.cloudcasting.bijin.portal.dto.JobAlertDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

@Data
@AllArgsConstructor
public class TodoForCastDto {
    private byte todoType;
    private String title;
    private String detail;
    private String url;
    private String imagePath;
    private Date created;
    private String jobName;
    private String jobToken;

    public TodoForCastDto (JobAlertDto jobAlert) {
        this(
            (byte)2,
            "お仕事の日が近づいています",
            "体調を万全にしてお仕事当日を迎えましょう",
            "",
            "",
            jobAlert.getWorkStartDatetime(),
            "",
            ""
        );

        // TODO表示用案件画像パス設定
        this.setMainImagePath(jobAlert.getMainImg(), jobAlert.getJobToken());

        String jobTypeStr = jobAlert.getJobType() == (byte)1 ? "offer" : "job";
        if(jobAlert.getJobType() == (byte)1){
            this.setUrl("/cast/" + jobTypeStr + "/" + jobAlert.getOfferToken());
        }else{
            this.setUrl("/cast/" + jobTypeStr + "/" + jobAlert.getJobToken());
        }
        
    }

    public TodoForCastDto (byte todoType ,JobForTodo jobForTodo) {
        this(
            (byte)3,
            "",
            "",
            "",
            "",
            jobForTodo.getCreated(),
            "",
            ""
        );

        String jobTypeStr = jobForTodo.getJobType() == (byte)1 ? "offer" : "job";
        String jobToken = BigIntObfuscator.obfuscateForJobId(jobForTodo.getId(), jobForTodo.getJobType());
        Long offerOrSubscriberId = jobForTodo.getOfferId() == null ? jobForTodo.getSubscriberId() : jobForTodo.getOfferId();
        this.setJobName(jobForTodo.getJobName());
        this.setJobToken(jobToken);
        // TODO表示用案件画像パス設定
        this.setMainImagePath(jobForTodo.getMainImg(), jobToken);
        this.setTodoType(todoType);
        if(todoType == (byte)1){
            this.setTitle("新着メッセージが届いています");
            this.setDetail("内容を確認しましょう");
            this.setUrl("/cast/message/" + jobTypeStr + "/" + offerOrSubscriberId);
        }else if(todoType == (byte)2){
            this.setTitle("完了報告をしてください");
            this.setDetail("報告後に報酬（ギャラ）のお手続きをします。");
            if(jobForTodo.getJobType() == (byte)1) {
                this.setUrl("/cast/history/" + jobTypeStr + "/" + BigIntObfuscator.obfuscate(jobForTodo.getOfferId()));
            } else {
                this.setUrl("/cast/history/" + jobTypeStr + "/" + jobToken);
            }
        }else if(todoType == (byte)3){
            String offerToken = BigIntObfuscator.obfuscate(jobForTodo.getOfferId());
            this.setTitle("指名オファーが届きました");
            this.setDetail("承諾する/しないに関わらず必ず回答してください");
            this.setUrl("/cast/" + jobTypeStr + "/" + offerToken);
        }

    }

    private void setMainImagePath(String mainImg, String jobToken){
        if(StringUtils.isNotEmpty(mainImg) && !mainImg.equals("delete")){
            this.setImagePath("/uploaded/job/"+ jobToken + "/" + mainImg);
        }else{
            this.setImagePath("/images/enterprise/no-image.png");
        }
    }

}
