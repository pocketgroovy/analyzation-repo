package jp.cloudcasting.bijin.portal.form;


import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

/**
 * 応募者登録フォーム
 */
@Data
@ToString
public class CheckSubscriberForm{
	
    private String profileCode;
	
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
    private String email;
	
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
    
    private String imagePath;

	private String myAppeal;

	@NotNull(message = "【確認事項】稼働場所を確認の上、チェックを入れてください")
	private String check1;

	@NotNull(message = "【確認事項】稼動日時スケジュールを確認の上、チェックを入れてください")
	private String check2;

	@NotNull(message = "【確認事項】応募資格年齢を確認の上、チェックを入れてください")
	private String check3;

	@NotNull(message = "【確認事項】その他注意事項を確認の上、チェックを入れてください")
	private String check4;

	@NotNull(message = "【確認事項】キャンセルポリシーを確認の上、チェックを入れてください")
	private String check5;

	//HBlAB 20210209 add movie check
	private String movie;
}
