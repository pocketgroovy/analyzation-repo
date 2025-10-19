package jp.cloudcasting.bijin.portal.thread;

import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.SubscriberForMultipleMessage;
import jp.cloudcasting.bijin.portal.dto.CastInfoDto;
import jp.cloudcasting.bijin.portal.helper.CastHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.mail.MessagingException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by k-kato on 2017/01/31.
 */
public class MailThread extends Thread{

    //変数の宣言
    private List<SubscriberForMultipleMessage> subscribers;
    private String clientName;
    private Byte subscriberStatus;
    private DatabaseService databaseService;
    private MailerService mailerService;
    private MailMessageService mailMessageService;
    private String use;

    //応募者への一括メール送信用
    public MailThread(List<SubscriberForMultipleMessage> subscribers, String clientName, Byte subscriberStatus, String use, MailerService mailerService, MailMessageService mailMessageService, DatabaseService databaseService){
        this.subscribers = subscribers;
        this.clientName = clientName;
        this.subscriberStatus = subscriberStatus;
        this.use = use;
        this.mailerService = mailerService;
        this.mailMessageService = mailMessageService;
        this.databaseService = databaseService;
    }

    public void run(){
        Map<Long, String> mapCastInfo = handleMapCastInfo(subscribers);
        if("応募結果更新".equals(use)) {
            for (SubscriberForMultipleMessage subscriber : subscribers) {
                try {
                    Long modelId = subscriber.getSns().getModelId();
                    // 「合格」に更新時は、「検討中 合格候補」となるため、メール送信しない。
                    if (subscriberStatus == (byte) 3 && subscriber.getSubscriberStatus() != subscriberStatus) {
                        // ステータス:検討中
                        if(!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId)) {
                            String email = mapCastInfo.get(modelId);
                            if(!StringUtils.isEmpty(email)) {
                                mailerService.sendMail(email, "【クラウドキャスティング】選考結果＜検討中＞のお知らせ", mailMessageService.subscriberSubstituteMessage(subscriber.getNickname(), clientName, subscriber.getJob().getJobName(), subscriber.getJob().getWorkStartDatetime()));
                            }
                        }
                    } else if (subscriberStatus==(byte)4 && subscriber.getSubscriberStatus() != subscriberStatus) {
                        // ステータス:不合格
                        if(!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId)) {
                            String email = mapCastInfo.get(modelId);
                            if(!StringUtils.isEmpty(email)) {
                                mailerService.sendMail(email, "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessage(subscriber.getNickname(), clientName, subscriber.getJob().getJobName()));
                            }
                        }
                    }
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            }
        }else{
            for (SubscriberForMultipleMessage subscriber : subscribers) {
                try {
                    Long modelId = subscriber.getSns().getModelId();
                    if(!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId)) {
                        String email = mapCastInfo.get(modelId);
                        if(!StringUtils.isEmpty(email)) {
                            mailerService.sendMail(email, "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(subscriber.getNickname(), clientName));
                        }
                    }
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private Map<Long, String> handleMapCastInfo(List<SubscriberForMultipleMessage> subscribers) {
        if(!CollectionUtils.isEmpty(subscribers)) {
            List<Long> subscriberIds = CastHelper.handleSubscriberIds(subscribers);
            List<CastInfoDto> castInfos = databaseService.getEmailSubscriber(subscriberIds);
            if(!CollectionUtils.isEmpty(castInfos)) {
                Map<Long, String> result = new HashMap<>();
                castInfos.forEach(castInfo -> result.put(castInfo.getId(), castInfo.getEmail()));
                return result;
            }
        }

        return Collections.emptyMap();
    }
}
