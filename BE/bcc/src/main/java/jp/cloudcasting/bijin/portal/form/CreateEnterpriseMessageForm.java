package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.sql.Timestamp;

/**
 * メッセージ登録フォーム
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEnterpriseMessageForm {

    private Long id;
    private long senderUserId;
    private long receiverUserId;
    @Length(max = Constants.Message.MESSAGE_MAX_LENGTH)
    private String message;
    private String attached;
    private boolean hasRead;
    private Timestamp createdAt;

    /**
     * 一括メッセージ用フォームからの生成
     * @param form
     */
    public CreateEnterpriseMessageForm(CreateEnterpriseMultipleMessageForm form) {
        senderUserId = form.getSenderUserId();
        message = form.getMessage();
        attached = form.getAttached();
        hasRead = form.isHasRead();
        createdAt = form.getCreatedAt();
    }

    public String toString() {
        String str = "=== values ===" + System.lineSeparator();
        str += "ID: " + id + System.lineSeparator();
        str += "sender: " + senderUserId + System.lineSeparator();
        str += "receiver: " + receiverUserId + System.lineSeparator();
        str += "message: " + message + System.lineSeparator();
        str += "attached: " + attached + System.lineSeparator();
        str += "hasRead: " + hasRead + System.lineSeparator();
        str += "createdAt: " + createdAt + System.lineSeparator();

        return str;
    }
}