package jp.cloudcasting.bijin.v2.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.stream.Collectors;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.v2.model.dto.JobCancelForMailDto;
import jp.cloudcasting.bijin.v2.model.dto.JobInfoDto;

public class MailMessageUtils {

    private static final String JOB_CANCEL_CLIENT_FOOTER =
            "━━━━━━━━━━━━━━━\n" +
                    "クラウドキャスティング\n" +
                    "https://cloudcasting.jp/\n" +
                    "\n" +
                    "■ご利用ガイド：\n" +
                    "https://guide.cloudcasting.jp\n" +
                    "■お問い合わせ：\n" +
                    "https://cloudcasting.jp/contact/\n" +
                    "■お電話：\n" +
                    Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n" +
                    "（平日10:00〜18:00）\n" +
                    "\n" +
                    "【運営会社】\n" +
                    "BIJIN&Co.株式会社\n" +
                    Constants.CompanyDetail.ADDRESS +
                    "https://www.bijin-co.jp/";

    public static String adminApproveJobCancelMessage(String jobCancelHashId, JobCancelForMailDto infoDto) {
        String clientName = getClientNameInShort(infoDto.getClientName(), infoDto.getCorporateAbbreviation(), infoDto.getUsageCorporateAbbreviation());
        return clientName + "さま\n" +
                "\n" +
                "ご申請いただいたキャンセル申請を承認いたしました。\n" +
                "\n" +
                "詳細は決済内容詳細画面からご確認ください。\n" +
                "----------------------------------------\n" +
                "\n" +
                "▼キャンセルされた決済\n" +
                "■オファー名\n" +
                infoDto.getJobName() + "\n" +
                "https://" + (infoDto.getSubdomain() == null ? "" : (infoDto.getSubdomain() + ".")) + "cloudcasting.jp/client/settlement/detail/" + jobCancelHashId + "\n" +
                "\n" +
                "■対象キャスト\n" +
                "キャスト名：" + infoDto.getCastName() + "\n" +
                "プロフィールコード：" + infoDto.getProfileCode() + "\n" +
                "\n" +
                "※ 確認にはログインが必要です\n" +
                "\n" +
                "----------------------------------------\n" +
                "\n" +
                "※カード決済の場合\n" +
                "カード会社のよって反映までお時間がかかる可能性がございます。予め、ご了承くださいませ。\n" +
                "\n" +
                "\n" +
                JOB_CANCEL_CLIENT_FOOTER;
    }

    public static String adminRejectJobCancelMessage(String jobCancelHashId, JobCancelForMailDto infoDto) {
        String clientName = getClientNameInShort(infoDto.getClientName(), infoDto.getCorporateAbbreviation(), infoDto.getUsageCorporateAbbreviation());
        return clientName + "さま\n" +
                "\n" +
                "ご申請いただいたキャンセル申請を否認いたしました。\n" +
                "\n" +
                "----------------------------------------\n" +
                "\n" +
                "▼キャンセルされた決済\n" +
                "■オファー名\n" +
                infoDto.getJobName() + "\n" +
                "https://" + (infoDto.getSubdomain() == null ? "" : (infoDto.getSubdomain() + ".")) + "cloudcasting.jp/client/settlement/detail/" + jobCancelHashId + "\n" +
                "\n" +
                "■対象キャスト\n" +
                "キャスト名：" + infoDto.getCastName() + "\n" +
                "プロフィールコード：" + infoDto.getProfileCode() + "\n" +
                "\n" +
                "※ 確認にはログインが必要です\n" +
                "\n" +
                "----------------------------------------\n" +
                "\n" +
                "否認理由などご不明な点がある場合はこのメールへの返信、もしくは問い合わせフォームよりお問い合わせください。\n" +
                "\n" +
                "----------------------------------------\n" +
                "\n" +
                "［お問い合わせフォーム］\n" +
                "https://cloudcasting.jp/contact/\n" +
                "\n" +
                "----------------------------------------" +
                "\n" +
                "\n" +
                JOB_CANCEL_CLIENT_FOOTER;
    }

    public static String adminNotifyJobCancelMessage(JobInfoDto infoDto, String orderIds, String jobToken) {
        String castNames = infoDto
                .getCasts()
                .stream()
                .map(JobInfoDto.CastInfoDto::getModelName)
                .collect(Collectors.joining(", "));

        String profileCodes = infoDto
                .getCasts()
                .stream()
                .map(JobInfoDto.CastInfoDto::getProfileCode)
                .collect(Collectors.joining(", "));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");

        String clientNameInShort = getClientNameInShort(infoDto.getClientName(), infoDto.getCorporateAbbreviation(), infoDto.getUsageCorporateAbbreviation());

        long jobId = 10000000000000L + infoDto.getJobId();
        StringBuilder strJobId = new StringBuilder(String.valueOf(jobId));
        String dataJobToken = "";
        if(infoDto.getJobType() == 0) {
            if(infoDto.getClientTypeId() == 1) {
                dataJobToken = "JB" + strJobId.delete(0, 1).toString();
            } else if(infoDto.getClientTypeId() == 3) {
                dataJobToken = "PJ" + strJobId.delete(0, 1).toString();
            } else if(infoDto.getClientTypeId() == 8) {
                dataJobToken = "AJ" + strJobId.delete(0, 1).toString();
            }
        } else if (infoDto.getJobType() == 1) {
            if(infoDto.getClientTypeId() == 1) {
                dataJobToken = "OF" + strJobId.delete(0, 1).toString();
            } else if(infoDto.getClientTypeId() == 3) {
                dataJobToken = "PO" + strJobId.delete(0, 1).toString();
            } else if(infoDto.getClientTypeId() == 8) {
                dataJobToken = "AO" + strJobId.delete(0, 1).toString();
            }
        }

        return  "《キャンセル申請》\n" +
                "\n" +
                "◆クライアント名：" + clientNameInShort + "\n" +
                "◆案件ID：" + dataJobToken + "\n" +
                "◆案件ID乱数：" + jobToken + "\n" +
                "◆案件名\n" +
                infoDto.getJobName() + "\n" +
                "◆決済ID：" + orderIds + "\n" +
                "――――――――――――――――――――――――――――――――――――――――――\n" +
                "\n" +
                "◆キャスト名：" + castNames + "\n" +
                "◆キャストコード：" + profileCodes + "\n" +
                "\n" +
                "――――――――――――――――――――――――――――――――――――――――――\n" +
                "\n" +
                "◆申請日：" + sdf.format(new Date()) +"\n";
    }

    public static String getClientNameInShort(String clientName, String corporateAbbreviation, Byte usageCorporateAbbreviation) {
        if (usageCorporateAbbreviation == null) {
            return clientName;
        } else {
            switch (usageCorporateAbbreviation) {
                case 0:
                    return clientName;
                case 1:
                    return corporateAbbreviation + clientName;
                case 2:
                    return clientName + corporateAbbreviation;
            }
        }
        return null;
    }
}
