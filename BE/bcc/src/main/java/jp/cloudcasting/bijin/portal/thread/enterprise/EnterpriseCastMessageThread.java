package jp.cloudcasting.bijin.portal.thread.enterprise;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.HashMap;
import javax.mail.MessagingException;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.PropertyAccessorFactory;
import jp.cloudcasting.bijin.common.entity.CommonMessage;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.form.CreateEnterpriseMessageForm;
import jp.cloudcasting.bijin.portal.form.CreateEnterpriseMultipleMessageForm;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseModelTagDto;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;

/**
 * Created by meguro 2020/5/19
 * 任意の数のメッセージ受信者に対する処理
 * ・メッセージ作成
 * ・メール送信
 * ・LINE通知
 * ・画像パス生成
 * 結合度が高いので今後修正
 */
public class EnterpriseCastMessageThread extends Thread {

    private static String MESSAGE_SEND = "新しいメッセージを受信しました。" + "ログインして「メッセージ」をご確認ください。" + "メッセージ内容によっては返信が必要な場合があります。"
            + "その際は＜至急ご返信＞をお願いします。" + "https://cloudcasting.jp/cast/login-form";
    private static String[] COMMON_MESSAGE_IMAGE_NAMES = {"attached"};
    private static String COMMON_MESSAGE_UPLOAD_DIRECTORY = "common-message";

    private EnterpriseModelTagDto user;
    private String clientName;
    private LineNotify lineNotify;
    private MailerService mailerService;
    private MailMessageService mailMessageService;

    public EnterpriseCastMessageThread(
            EnterpriseModelTagDto user,
            String clientName,
            LineNotify lineNotify,
            MailerService mailerService,
            MailMessageService mailMessageService
    ) {
        this.user = user;
        this.clientName = clientName;
        this.lineNotify = lineNotify;
        this.mailerService = mailerService;
        this.mailMessageService = mailMessageService;
    }

    public void run() {
            try {
                if (Objects.nonNull(user)) {

                    // LINE通知
                    if (Objects.nonNull(user.getLineAccessToken())) {
                        lineNotify.callEvent(user.getLineAccessToken(), MESSAGE_SEND);
                    }

                    // メール通知
                    if (Objects.nonNull(user.getEmail())) {
                        mailerService.sendMail(user.getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(user.getName(), clientName));
                    }
                }
            } catch(Exception e) {
                e.printStackTrace();
            }
    }
}
