package jp.cloudcasting.bijin.portal.dto.enterprise;

import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import jp.cloudcasting.bijin.portal.EnterpriseConstants;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;

@Data
@AllArgsConstructor
@ToString
public class EnterpriseUpdateInformationDto implements java.io.Serializable {

    private Long objectId;
    private byte type;
    private String userName;
    private String jobName;
    private String agencyCode;
    private Timestamp createdAt;

    public String makeLabel() {
        String information;
        switch (type) {
            case EnterpriseConstants.UpdateInformation.JOB_SETTLEMENT_COMPLETED:
                information = userName + " さんの起用が確定しました。｜" + jobName;
                break;
            case EnterpriseConstants.UpdateInformation.CLIENT_MESSAGE_RECEIVED:
                information = userName + " さんへメッセージが届いています｜" + jobName;
                break;
            case EnterpriseConstants.UpdateInformation.CAST_OFFERED:
                information = userName + " さんへ指名オファーが届いています｜" + jobName;
                break;
            case EnterpriseConstants.UpdateInformation.JOB_APPROVED:
                information = "申請したオファーが承認されました｜" + jobName;
                break;
            case EnterpriseConstants.UpdateInformation.CAST_MESSAGE_RECEIVED:
                information = userName + " さんからメッセージが届いています";
                break;
            default:
                information = "-";
        }
        return information;
    }

    public String getEmailTitle() {
        String title;
        switch (type) {
            case EnterpriseConstants.UpdateInformation.JOB_SETTLEMENT_COMPLETED:
                title = "【起用確定】所属キャストの起用が確定しました｜クラウドキャスティング";
                break;
            case EnterpriseConstants.UpdateInformation.CLIENT_MESSAGE_RECEIVED:
                title = "【クライアントからメッセージ】所属キャストへのメッセージが届きました｜クラウドキャスティング";
                break;
            case EnterpriseConstants.UpdateInformation.CAST_OFFERED:
                title = "【指名オファー】所属キャストへのオファーが届きました｜クラウドキャスティング";
                break;
            case EnterpriseConstants.UpdateInformation.JOB_APPROVED:
                title = "【オファー公開】申請いただいたオファーが公開されました｜クラウドキャスティング";
                break;
            case EnterpriseConstants.UpdateInformation.CAST_MESSAGE_RECEIVED:
                title = "【キャストからメッセージ】所属キャストからメッセージが届きました｜クラウドキャスティング";
                break;
            default:
            title = "-";
        }
        return title;
    }



    public String makeLink() {
        String link;
        switch (type) {
            case EnterpriseConstants.UpdateInformation.JOB_SETTLEMENT_COMPLETED:
                link = EnterpriseConstants.URL.LINK_TO_CAST_LIST;
                break;
            case EnterpriseConstants.UpdateInformation.CLIENT_MESSAGE_RECEIVED:
                link = EnterpriseConstants.URL.LINK_TO_MESSAGE_CLIENT;
                break;
            case EnterpriseConstants.UpdateInformation.CAST_OFFERED:
                link = EnterpriseConstants.URL.LINK_TO_ENTRY_NOMINATE;
                break;
            case EnterpriseConstants.UpdateInformation.JOB_APPROVED:
                link = EnterpriseConstants.URL.LINK_TO_CREATE_OFFER;
                break;
            case EnterpriseConstants.UpdateInformation.CAST_MESSAGE_RECEIVED:
                link = EnterpriseConstants.URL.LINK_TO_MESSAGE_CAST;
                break;
            default:
                link = EnterpriseConstants.URL.LINK_TO_HOME;
        }
        return link;
    }

    public boolean canMakeLink(AuthUserDto auth) {
        if (auth.isProduction()) {
            return true;
        } else if (auth.isAgency()) {
            if (this.type == EnterpriseConstants.UpdateInformation.JOB_SETTLEMENT_COMPLETED || this.type == EnterpriseConstants.UpdateInformation.JOB_APPROVED) {
                return true;
            } else if (this.type == EnterpriseConstants.UpdateInformation.CAST_MESSAGE_RECEIVED && auth.isHighAgency()) {
                return true;
            }
        }
        return false;
    }

    public String makeInformation() {

        String information = "-------";
        information += "objectId: " + objectId + System.lineSeparator();
        information += "type: " + objectId + System.lineSeparator();
        information += "userName: " + objectId + System.lineSeparator();
        information += "jobName: " + objectId + System.lineSeparator();
        information += "agencyCode: " + objectId + System.lineSeparator();
        information += "createdAt: " + objectId + System.lineSeparator();
        information += "-------";

        return information;
    }

}


