package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.MessageDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * メッセージ登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateMessageForm extends RecordForm<Message, MessageDto> {
	    public CreateMessageForm() {
	        super(Message.class, MessageDto.class);
	    }
	
    private Long subscriberId;
    
    private Long offerId;
	
    private Long senderId;
    
    private Byte senderType;
    
    private Date senderDatetime;
	
    private Long receiverId;
    
    private Byte receiverType;
	
	@Length(max = Constants.Message.MESSAGE_MAX_LENGTH)
    private String message;
	
	private Byte targetStatus;
	
	private Byte jobType;

	private String img;

    private List<Long> subscriberIds;

    private String fileName;

    private long jobId;

    private long modelId;
}