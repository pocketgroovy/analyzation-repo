package jp.cloudcasting.bijin.portal.form;


import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * 応募者編集フォーム
 */
@Data
@ToString
public class EditSubscriberForm {

    public EditSubscriberForm() {}

    public EditSubscriberForm(Subscriber src) {
        subscriberId = src.getId();
        subscriberStatus = src.getSubscriberStatus();
        subscriberStatusText = src.getSubscriberStatusText();
        version = src.getVersion();
    }
    
	private Long subscriberId;
	
    private byte subscriberStatus;
    
    @Length(max = Constants.Subscriber.FREEQUESTION_MAX_LENGTH)
    private String subscriberStatusText;
	
    private Long version;
    
    private String subscriberList;

    private byte jobType;

    public List<Long> getSubscriberIdList() {
        List<Long> subscriberIdList = new ArrayList<>();
        String[] elements = subscriberList.split(",");
        for (String element : elements) {
            subscriberIdList.add(Long.parseLong(element));
        }
        return subscriberIdList;
    }
	
}