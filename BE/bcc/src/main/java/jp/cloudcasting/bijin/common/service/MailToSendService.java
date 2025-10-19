package jp.cloudcasting.bijin.common.service;

import jp.cloudcasting.bijin.common.dto.MailToSendDto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class MailToSendService {
    @Autowired
    MailerService mailerService;

    @Autowired
    AutoMessageOfferRepository autoMessageOfferRepository;

    @Autowired
    UserForEmailRepository userForEmailRepository;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    AllianceCustomRepository allianceCustomRepository;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    LineNotify lineNotify;

    public void sendMailNotification(Offer offer, byte status, boolean isSendLine, boolean isSendClient) throws MessagingException {
        //send mail
        AutoMessageOffer autoMessage = autoMessageOfferRepository.findByOfferIdAndOfferStatus(offer.getJob().getId(), status);
        String subdomain = "";
        String allianceName = "";
        String helpEmail = "";
        //client information
        UserForEmail client = userForEmailRepository.getOne(offer.getJob().getClientId());
        //cast information
        UserForEmail cast = userForEmailRepository.getOne(offer.getTalent().getUserId());
        //setting to client
        if (isSendClient && Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
            Long allianceId = client.getAllianceId();
            byte typeId = client.getTypeId();
            if (allianceId != null) {
                Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
                if (clientAlliance.isPresent()) {
                    subdomain = clientAlliance.get().getSubdomain();
                    allianceName = clientAlliance.get().getName();
                    helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
                }
            }
            sendMessageNoticeMailToClient(subdomain, allianceName, helpEmail, client, true, typeId);
        }
        //setting to cast
        if (Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
            //send Line to cast
            Model model = modelRepository.getOne(offer.getTalent().getUserId());
            if (isSendLine && model.getSns() != null && model.getSns().getLineAccessToken() != null)
                lineNotify.callEvent(
                        model.getSns().getLineAccessToken(),
                        Constants.Line.LineNotification);
            //send mail
            mailerService.sendMail(
                    cast.getEmail(),
                    "【クラウドキャスティング】新しいメッセージを受信しました",
                    mailMessageService.getClientMessage(cast.getName(), client.getName()));
        }
    }

    public void sendMessageNoticeMailToClient(String subdomain, String allianceName, String helpEmail, UserForEmail user, boolean isSendEmailToClient, byte typeId) throws MessagingException {
        String mailTitle = "お知らせ｜クラウドキャスティング｜事務局から新しいメッセージを受信しました";
        if (isSendEmailToClient) {
            if (StringUtils.isNotEmpty(subdomain)) {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminAllianceMessage(user.getName(),
                                subdomain,
                                helpEmail,
                                allianceName
                        ));
            } else if (typeId == 8) {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminAgentMessage(user.getName()));
            } else if (typeId == 3) {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminProductionMessage(user.getName()));
            } else {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminClientMessage(user.getName()));
            }
        }
    }

    public void sendMessageNoticeMailToClientThread(String subdomain, String allianceName, String helpEmail, UserForEmail user, boolean isSendEmailToClient, byte typeId) throws MessagingException {
        String mailTitle = "お知らせ｜クラウドキャスティング｜事務局から新しいメッセージを受信しました";
        if (isSendEmailToClient) {
            if (StringUtils.isNotEmpty(subdomain)) {
                mailerService.sendMailThread(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminAllianceMessage(user.getName(),
                                subdomain,
                                helpEmail,
                                allianceName
                        ));
            } else if (typeId == 8) {
                mailerService.sendMailThread(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminAgentMessage(user.getName()));
            } else if (typeId == 3) {
                mailerService.sendMailThread(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminProductionMessage(user.getName()));
            } else {
                mailerService.sendMailThread(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminClientMessage(user.getName()));
            }
        }
    }

    public void sendOfferBatchMail(List<MailToSendDto> mails) {
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        if (!mails.isEmpty()) {
            CompletableFuture<Void> completableFuture = CompletableFuture.runAsync(() -> {
                for (MailToSendDto mail : mails) {
                    try {
                        // send mail
                        mailerService.sendMail(mail.getEmail(), mail.getSubject(), mail.getMessage());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            futures.add(completableFuture);

            // merge all futures into 1 combinedFuture
            CompletableFuture<Void> combinedFuture = CompletableFuture
                    .allOf(futures.toArray(new CompletableFuture[futures.size()]));

            // wait for combinedFuture to complete, then all futures are complete
            try {
                combinedFuture.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}
