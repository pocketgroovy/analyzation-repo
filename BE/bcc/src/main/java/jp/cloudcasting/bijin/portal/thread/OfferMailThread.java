package jp.cloudcasting.bijin.portal.thread;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.OfferForMultipleMessage;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;

import javax.mail.MessagingException;
import java.util.List;

/**
 * Created by t-iihara on 2017/04/18.
 */
public class OfferMailThread extends Thread{

    //変数の宣言
    private List<OfferForMultipleMessage> offers;
    private String clientName;
    private Byte subscriberStatus;
    private MailerService mailerService;
    private MailMessageService mailMessageService;
    private String use;

    //応募者への一括メール送信用
    public OfferMailThread(List<OfferForMultipleMessage> offers, String clientName, Byte subscriberStatus, String use, MailerService mailerService, MailMessageService mailMessageService){
        this.offers = offers;
        this.clientName = clientName;
        this.subscriberStatus = subscriberStatus;
        this.use = use;
        this.mailerService = mailerService;
        this.mailMessageService = mailMessageService;
    }

    public void run(){
        if("応募結果更新".equals(use)) {
            for (OfferForMultipleMessage offer : offers) {
                try {
                    // 「合格」に更新時は、「検討中 合格候補」となるため、メール送信しない。
                    if (subscriberStatus==(byte)3) {
                        // ステータス:検討中
                        mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【クラウドキャスティング】選考結果＜検討中＞のお知らせ", mailMessageService.subscriberSubstituteMessage(offer.getUserByReceiverId().getName(), clientName, offer.getJob().getJobName(), offer.getJob().getWorkStartDatetime()));
                    } else if (subscriberStatus==(byte)4) {
                        // ステータス:不合格
                        mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessage(offer.getUserByReceiverId().getName(), clientName, offer.getJob().getJobName()));
                    }
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            }
        }else{
            for (OfferForMultipleMessage offer : offers) {
                try {
                    mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(offer.getUserByReceiverId().getName(), clientName));
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
