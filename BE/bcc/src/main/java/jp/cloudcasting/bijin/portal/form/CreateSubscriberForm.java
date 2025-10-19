package jp.cloudcasting.bijin.portal.form;


import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.SubscriberDto;
import jp.cloudcasting.bijin.portal.dto.SubscriberV2Dto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

/**
 * 応募者登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateSubscriberForm extends RecordForm<Subscriber, SubscriberV2Dto> {
    public CreateSubscriberForm() {
        super(Subscriber.class, SubscriberV2Dto.class);
    }

	public Long getJobId() {
		return BigIntObfuscator.deobfuscate(jobId);
	}

	public String getObfuscatedJobId() {
        return jobId;
    }
	
    private String jobId;
	
    private Job job;
	
    private String profileCode;
	
    private byte subscriberStatus = 0;
	
    private String subscriberStatusText = null;
	
	@NotEmpty(message="氏" + ApiErrors.NOT_EMPTY)
	@Length(max = Constants.Subscriber.SHORT_NAME_MAX_LENGTH,message = "氏は{max}" + ApiErrors.BIG_LENGTH)
    private String lastName;
	
	@NotEmpty(message="名" + ApiErrors.NOT_EMPTY)
	@Length(max = Constants.Subscriber.SHORT_NAME_MAX_LENGTH,message = "名は{max}" + ApiErrors.BIG_LENGTH)
    private String firstName;
	
	@NotEmpty(message="ニックネーム" + ApiErrors.NOT_EMPTY)
	@Length(max = Constants.Subscriber.NAME_MAX_LENGTH,message = "ニックネームは{max}" + ApiErrors.BIG_LENGTH)
    private String nickname;
	
	@NotNull(message="年齢" + ApiErrors.NOT_EMPTY)
    private byte age;
	
	@NotNull(message="身長" + ApiErrors.NOT_EMPTY)
	private int height;
	
//	@NotEmpty(message="メールアドレス" + ApiErrors.NOT_EMPTY)
//	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
//	@Length(max = Constants.Subscriber.EMAIL_MAX_LENGTH,message = "メールアドレスは{max}" + ApiErrors.BIG_LENGTH)
    // private String email;
	
	@NotEmpty(message="電話番号" + ApiErrors.NOT_EMPTY)
	@Length(max = Constants.Subscriber.TEL_FAX_MAX_LENGTH,message = "電話番号は{max}" + ApiErrors.BIG_LENGTH)
    private String tel;
	
//	@NotEmpty(message="郵便番号" + ApiErrors.NOT_EMPTY)
//	@Length(max = Constants.Subscriber.ZIP_MAX_LENGTH,message = "郵便番号は{max}" + ApiErrors.BIG_LENGTH)
    private String zip;
	
//	@NotEmpty(message="住所" + ApiErrors.NOT_EMPTY)
//	@Length(max = Constants.Subscriber.ADDRESS_MAX_LENGTH,message = "住所は{max}" + ApiErrors.BIG_LENGTH)
    private String address;
	
	@Length(max = Constants.Subscriber.FREEQUESTION_MAX_LENGTH,message = "質問回答1は{max}" + ApiErrors.BIG_LENGTH)
    private String freeAnswer1;
	
	@Length(max = Constants.Subscriber.FREEQUESTION_MAX_LENGTH,message = "質問回答2は{max}" + ApiErrors.BIG_LENGTH)
    private String freeAnswer2;
    
	@Length(max = Constants.Subscriber.FREEQUESTION_MAX_LENGTH,message = "質問回答3は{max}" + ApiErrors.BIG_LENGTH)
    private String freeAnswer3;
    
	@Length(max = Constants.Subscriber.FREEQUESTION_MAX_LENGTH,message = "質問回答4は{max}" + ApiErrors.BIG_LENGTH)
    private String freeAnswer4;
    
	@Length(max = Constants.Subscriber.FREEQUESTION_MAX_LENGTH,message = "質問回答5は{max}" + ApiErrors.BIG_LENGTH)
    private String freeAnswer5;
    
    private String picture1;
    
    private String picture2;
    
    private String imagePath;

    private String myAppeal;
    
    private Long modelId;
	
    private Integer castServiceCommission = 0;
    
    private Boolean isNotified = false;
	
	private String movie;

    private String videoUrl;
	
}
