package jp.cloudcasting.bijin.portal.dto.enterprise;

import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import jp.cloudcasting.bijin.portal.EnterpriseConstants;


@Data
@AllArgsConstructor
@ToString
public class UpdateInformationDto {

    private int id;
    private Long objectId;
    private byte type;
    private String userName;
    private String jobName;
    private String agencyCode;
    private Timestamp createdAt;

    public String makeLabel() {
        String information;
        switch (type) {
            case 1:
                information = userName + " さんの起用が確定しました。｜" + jobName;
                break;
            case 2:
                information = userName + " さんへメッセージが届いています｜" + jobName;
                break;
            case 3:
                information = userName + " さんへ指名オファーが届いています｜" + jobName;
                break;
            case 4:
                information = "申請したオファーが承認されました｜" + jobName;
                break;
            case 5:
                information = userName + " さんからメッセージが届いています";
                break;
            default:
                information = "-";
        }
        return information;
    }

    public String makeLink() {
        String link;
        switch (type) {
            case 1:
                link = EnterpriseConstants.URL.LINK_TO_CAST_LIST;
                break;
            case 2:
                link = EnterpriseConstants.URL.LINK_TO_MESSAGE_CLIENT;
                break;
            case 3:
                link = EnterpriseConstants.URL.LINK_TO_ENTRY;
                break;
            case 4:
                link = EnterpriseConstants.URL.LINK_TO_CREATE_OFFER;
                break;
            case 5:
                link = EnterpriseConstants.URL.LINK_TO_MESSAGE_CAST;
                break;
            default:
                link = EnterpriseConstants.URL.LINK_TO_HOME;
        }
        return link;
    }


}