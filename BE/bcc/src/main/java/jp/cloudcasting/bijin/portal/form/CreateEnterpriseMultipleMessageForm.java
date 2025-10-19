package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.sql.Timestamp;
import java.util.List;


/**
 * メッセージ登録フォーム
 */
@Data
public class CreateEnterpriseMultipleMessageForm {

    private Long id;
    private long senderUserId;
    private boolean all;
    private List<Integer> tagIds;
    private String profileCodes;
    @Length(max = Constants.Message.MESSAGE_MAX_LENGTH)
    private String message;
    private String attached;
    private boolean hasRead;
    private Timestamp createdAt;

    public String toString() {
        String str = "=== values ===" + System.lineSeparator();
        str += "ID: " + id + System.lineSeparator();
        str += "sender: " + senderUserId + System.lineSeparator();
        str += "all: " + all + System.lineSeparator();;
        str += "profileCodes: " + profileCodes + System.lineSeparator();;
        str += "message: " + message + System.lineSeparator();
        str += "attached: " + attached + System.lineSeparator();
        str += "hasRead: " + hasRead + System.lineSeparator();
        str += "createdAt: " + createdAt + System.lineSeparator();

        return str;
    }
}