package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.dto.CreditCardAuthDto;
import jp.cloudcasting.bijin.common.dto.CreditCardCaptureDto;
import jp.cloudcasting.bijin.common.dto.CreditCardDeleteDto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.enums.IncreaseType.IncreaseRemunerationType;
import jp.cloudcasting.bijin.common.enums.message.OfferStatus;
import jp.cloudcasting.bijin.common.enums.message.SubscriberStatus;
import jp.cloudcasting.bijin.common.exception.GCSCreditServiceException;
import jp.cloudcasting.bijin.common.exception.GCSException;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.service.CreditService;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.common.service.MailToSendService;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.SettlementConfig.Status;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.form.CreateSettlementOrderForm;
import jp.cloudcasting.bijin.portal.form.CreditCardForm;
import jp.cloudcasting.bijin.portal.helper.CastHelper;
import jp.cloudcasting.bijin.portal.service.message.SendMessageService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.util.ListUtils;
import org.apache.commons.lang3.StringUtils;

import javax.mail.MessagingException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static jp.cloudcasting.bijin.portal.ButtonConstants.PAYMENT_COMPLETED_FOR_OFFER_MESSAGE;
import static jp.cloudcasting.bijin.portal.MessageConstants.PAYMENT_SUCCESSFUL_MESSAGE;
import static jp.cloudcasting.bijin.portal.URLConstants.DETAILED_CAST_POST_INFO_URL;

/**
 * アカウントサービス
 */
@Service
@Slf4j
public class SettlementOrderService {

    @Autowired
    CreditService creditService;

    @Autowired
    JobRepository jobRepository;

    @Autowired
    SettlementOrderRepository settlementOrderRepository;

    @Autowired
    SettlementConfigRepository settlementConfigRepository;

    @Autowired
    OfferRepository offerRepository;

    @Autowired
    DatabaseService databaseService;

    @Autowired
    SubscriberRepository subscriberRepository;

    @Autowired
    IncreaseRemunerationRepository increaseRemunerationRepository;

    @Autowired
    MailerService mailerService;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    LineNotify lineNotify;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    AllianceCustomRepository allianceCustomRepository;

    @Autowired
    SendMessageService sendMessageService;

    @Autowired
    MailToSendService mailToSendService;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CastHelper castHelper;

//    private static String OFFER_SETTLEMENT_MESSAGE = "【CLOUDCASTING】あなたへのオファーの結果が出ました。CLOUDCASTINGにログインして「あなたのお仕事履歴」「メッセージ」をご確認ください。";
    private static String JOB_SETTLEMENT_MESSAGE = "応募結果が【合格】になりました！"
                                                    +"至急「あなたのお仕事履歴」「メッセージ」をご確認ください。"
                                                    +"https://cloudcasting.jp/cast/login-form";

    //決済後のシステムメッセージ（クライアント宛て）
    private static String SETTLEMENT_SYSTEM_MESSAGE = System.getProperty("line.separator")
                                                      + System.getProperty("line.separator")
                                                      + "オファーが確定しました。" + System.getProperty("line.separator")
                                                      + "当日に向けた詳細確認はメッセージ上で行ってください。";

    public SettlementOrderDto order(CreateSettlementOrderForm form, AuthUserDto auth) throws MessagingException {
        return new OrderExecutor(form).execute(auth);
    }

    public SettlementOrderDto updateOrder(IncreaseRemuneration increaseRemuneration,SettlementOrderDto dto,CreditCardForm credit) throws MessagingException {
        return new OrderExecutor().executeUpdateFee(increaseRemuneration,dto,credit);
    }

    public SettlementOrderDto calculateJob(long jobId) {
        return new OrderExecutor().calculateJob(jobId);
    }

    public SettlementOrderDto calculateOffer(long offerId) {
        return new OrderExecutor().calculateOffer(offerId);
    }

    //応募者ID、報酬増額金額、メッセージIDから報酬増額の金額計算を行う(クライアント決済用)
    public SettlementOrderDto updateCalculateJob(long subscriberId, IncreaseRemuneration remuneration, long messageId) {
        return new OrderExecutor().updateCalculateJob(subscriberId, remuneration, messageId);
    }

    //指名ID、報酬増額金額、メッセージIDから報酬増額の金額計算を行う(クライアント決済用)
    public SettlementOrderDto updateCalculateOffer(long offerId, IncreaseRemuneration remuneration, long messageId) {
        return new OrderExecutor().updateCalculateOffer(offerId, remuneration, messageId);
    }

    //応募者ID、報酬増額金額、報酬増額IDから報酬増額の金額計算を行う(事務局増額詳細モーダル用)
    public SettlementOrderDto updateCalculateJobByRemunerationId(long subscriberId, IncreaseRemuneration remuneration, long remunerationId) {
        return new OrderExecutor().updateCalculateJobByRemunerationId(subscriberId, remuneration, remunerationId);
    }

    //指名ID、報酬増額金額、報酬増額IDから報酬増額の金額計算を行う(事務局増額詳細モーダル用)
    public SettlementOrderDto updateCalculateOfferByRemunerationId(long offerId, IncreaseRemuneration remuneration, long remunerationId) {
        return new OrderExecutor().updateCalculateOfferByRemunerationId(offerId, remuneration, remunerationId);
    }

    //事務局決済後報酬アップデート用金額再計算
    public SettlementOrderDto reCalculateJob(Job job,List<Offer> offerList,List<Subscriber> subscriberList,long matchingCommissionFreeCount) {
        return new OrderExecutor().reExecutor(job, offerList, subscriberList, matchingCommissionFreeCount);
    }

    public IncreaseRemuneration getIncreaseRemuneration(long id){
        return increaseRemunerationRepository.findByMessageId(id);
    }

    public IncreaseRemuneration getIncreaseRemunerationById(long id){
        return increaseRemunerationRepository.findById(id).orElse(null);
    }

    public SettlementOrderDto getSettlementOrderById(long id){
        return new SettlementOrderDto(settlementOrderRepository.findById(id).orElse(null));
    }

    public void updateCompletedFlgBySubscriber(long jobId){
        List<IncreaseRemuneration> list = increaseRemunerationRepository.updateCompletedFlgBySubscriber(jobId);
        for(IncreaseRemuneration entity : list){
            entity.setCompleteSettlementFlag((byte)1);
            increaseRemunerationRepository.save(entity);
        }
    }

    public void updateCompletedFlgByOffer(long jobId){
        List<IncreaseRemuneration> list = increaseRemunerationRepository.updateCompletedFlgByOffer(jobId);
        for(IncreaseRemuneration entity : list){
            entity.setCompleteSettlementFlag((byte)1);
            increaseRemunerationRepository.save(entity);
        }
    }

    // 増額決済完了　メール通知送信
    public void sendSettlementNotification(SettlementOrderDto settlementOrderDto) throws MessagingException {
        // 決済後サンクスメール送信
        User user = databaseService.getUser(settlementOrderDto.getJob().getClientId());
        Client client = databaseService.getClient(settlementOrderDto.getJob().getClientId());

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Long allianceId = user.getAllianceId();;
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        // 増額申請決済完了 メール通知(Client宛)
        String emailTitle = "決済完了｜クラウドキャスティング｜増額申請の決済が完了しました";
        byte typeId = user.getTypeId();

        if(StringUtils.isNotEmpty(subdomain)){
            // Allianceの場合
            mailerService.sendMail(
                user.getEmail(),
                emailTitle,
                mailMessageService.madePaymentIncreaseRemunerationAllianceMessage(
                    user.getName(),
                    subdomain,
                    helpEmail,
                    allianceName
                )
            );
        }else if(typeId == 8){
            // Agentの場合
            mailerService.sendMail(
                user.getEmail(),
                emailTitle,
                mailMessageService.madePaymentIncreaseRemunerationAgentMessage(
                    user.getName()
                )
            );
        }else if(typeId == 3){
            // プロダクションの場合
            mailerService.sendMail(
                user.getEmail(),
                emailTitle,
                mailMessageService.madePaymentIncreaseRemunerationProductionMessage(
                    user.getName()
                )
            );
        }else{
            // Clientの場合
            mailerService.sendMail(
                user.getEmail(),
                emailTitle,
                mailMessageService.madePaymentIncreaseRemunerationClientMessage(
                    user.getName()
                )
            );
        }
    }

    /**
     * 決済処理実行クラス
     */
    private class OrderExecutor {
        private CreateSettlementOrderForm form;
        private Job job;
        private Offer offer;

        private Date now;
        private SettlementOrderDto settlementOrderDto;
        private Status settlementConfigStatus = Constants.SettlementConfig.Status.ADMIN;
        private List<Subscriber> subscriberList;
        private List<Offer> offerList;
        private boolean isEmailFlgForIncrease;
        private boolean isEmailFlg;
        private Map<Long, String> mapCastInfo;

        private OrderExecutor(CreateSettlementOrderForm form) {
            this.form = form;

            if(form.getJobId() != null){
                this.job = jobRepository.findById(form.getJobId()).orElse(null);
                //TODO: jobIdでSettlementOrderのシステム手数料無料の人数を集計するSQLを追加
                long matchingCommissionFreeCount = settlementOrderRepository.matchingCommissionFreeCount(form.getJobId());
                long chengeMatchingCommissionFreeCount = settlementOrderRepository.chengeMatchingCommissionFreeCount(form.getJobId());
                matchingCommissionFreeCount = matchingCommissionFreeCount - chengeMatchingCommissionFreeCount;

                if(job.getJobType() == 0){
                    subscriberList = getSubscriberSettlementEnable(form.getJobId());
                    mapCastInfo = castHelper.handleMapCastInfo(subscriberList);
                    settlementOrderDto = new Culculator(settlementConfigStatus.get()).execute(job, subscriberList, matchingCommissionFreeCount,false);
                }else{
                    offerList = getOfferSettlementEnable(form.getJobId());
                    settlementOrderDto = new Culculator(settlementConfigStatus.get()).executeByOffer(job, offerList, matchingCommissionFreeCount,false);
                }
            }else if(form.getOfferId() != null){
                this.offer = offerRepository.findById(form.getOfferId()).orElse(null);
                offerList = getOfferSettlementEnable(form.getOfferId());
                settlementOrderDto = new Culculator(settlementConfigStatus.get()).execute(offer);
            }
            this.now = new Date();
        }

        private SettlementOrderDto reExecutor(Job job,List<Offer> offerList,List<Subscriber> subscriberList,long matchingCommissionFreeCount) {
            if(subscriberList != null){
                return new Culculator(settlementConfigStatus.get()).execute(job, subscriberList, matchingCommissionFreeCount,true);
            }else{
                return new Culculator(settlementConfigStatus.get()).executeByOffer(job, offerList, matchingCommissionFreeCount,true);
            }
        }


        private OrderExecutor(){};

        private List<Subscriber> getSubscriberSettlementEnable(Long jobId){
            return subscriberList = subscriberRepository.findByJobId(jobId).stream().filter(subscriber -> {
                    return subscriber.getSubscriberStatus() == Constants.Subscriber.SubscriberStatus.PASS &&
                           subscriber.getSettlementStatus() == Constants.Subscriber.SettlementStatus.BEFORE.get();
                }).collect(Collectors.toList());
        }

        private List<Offer> getOfferSettlementEnable(Long jobId){
            return offerList = offerRepository.findByJobId(jobId).stream().filter(offer -> {
                    return offer.getStatus() == Constants.Offer.OfferStatus.ESTABLISHMENT ||
                           offer.getStatus() == Constants.Offer.OfferStatus.WAITING_PAYMENT;
                }).collect(Collectors.toList());
        }

        private SettlementOrderDto calculateOffer(long offerId){
            Job job = jobRepository.findById(offerId).orElse(null);
            offerList = getOfferSettlementEnable(offerId);
            System.out.println("START matchingCommissionFreeCount()");
            long matchingCommissionFreeCount = settlementOrderRepository.matchingCommissionFreeCount(job.getId());
            long chengeMatchingCommissionFreeCount = settlementOrderRepository.chengeMatchingCommissionFreeCount(job.getId());
            matchingCommissionFreeCount = matchingCommissionFreeCount - chengeMatchingCommissionFreeCount;
            return new Culculator(settlementConfigStatus.get()).executeByOffer(job, offerList, matchingCommissionFreeCount,false);
        }

        private SettlementOrderDto calculateJob(long jobId){
            Job job = jobRepository.findById(jobId).orElse(null);
            subscriberList = getSubscriberSettlementEnable(jobId);
            long matchingCommissionFreeCount = settlementOrderRepository.matchingCommissionFreeCount(job.getId());
            long chengeMatchingCommissionFreeCount = settlementOrderRepository.chengeMatchingCommissionFreeCount(job.getId());
            matchingCommissionFreeCount = matchingCommissionFreeCount - chengeMatchingCommissionFreeCount;
            return new Culculator(settlementConfigStatus.get()).execute(job, subscriberList, matchingCommissionFreeCount,false);
        }

        private SettlementOrderDto updateCalculateJob(long subscriberId, IncreaseRemuneration remuneration, long messageId) {
            int addFee = remuneration.getAddFee();
            Subscriber subscriber = subscriberRepository.findById(subscriberId).orElse(null);
            //初回決済時に決済したsubscriber一覧を取得
            List<Subscriber> list = subscriberRepository.findBySettlementOrderId(subscriber.getSettlementOrderId());
            List<CalcAddFeeDto> calcDto = new ArrayList<>();
            //subscriber一覧にあるsubscriberかつ今回追加決済をするキャスト以外の現時点での報酬額を取得する。
            for(Subscriber entity : list){
                if(subscriberId != entity.getId()){
                    //各応募者の増額金額の合計金額を取得
                    Long sumRemuneration = increaseRemunerationRepository.calcAddFeeBySubscriberId(entity.getId(),messageId);
                    //増額した金額と案件に設定された１人あたりの報酬からキャスト１人あたりの総報酬を算出
                    long calcFee = (long)(entity.getAddFee() != null ? entity.getAddFee() : 0) + (sumRemuneration != null ? sumRemuneration : 0) + (long)entity.getJob().getAppearanceFee();
                    calcDto.add(new CalcAddFeeDto(
                            calcFee,
                            entity.getId()
                    ));
                }
            }
            //初回決済情報を取得
            SettlementOrder order = settlementOrderRepository.findById(subscriber.getSettlementOrderId()).orElse(null);
            //決済を行うキャストの今回決済を行う追加決済を除いた今まで追加決済を取得
            List<IncreaseRemuneration> remunerationList = increaseRemunerationRepository.findCompletedAddFeeBySubscriberIdAndMessageId(subscriberId,messageId);
            //取得した情報を元に決済金額計算
            return new Culculator(settlementConfigStatus.get()).updateExecute(subscriber.getJob(), addFee, remuneration.getIncreaseType(), remunerationList, null, subscriber, calcDto, order.getMatchingCommissionFreeCount());
        }

        private SettlementOrderDto updateCalculateOffer(long offerId, IncreaseRemuneration remuneration, long messageId) {
            int addFee = remuneration.getAddFee();
            Offer offer = offerRepository.findById(offerId).orElse(null);
            //初回決済時に決済したoffer一覧を取得
            List<Offer> list = offerRepository.findBySettlementOrderId(offer.getSettlementOrderId());
            List<CalcAddFeeDto> calcDto = new ArrayList<>();
            //offer一覧にあるofferかつ今回追加決済をするキャスト以外の現時点での報酬額を取得する。
            for (Offer entity : list) {
                if (offerId != entity.getId()) {
                    Long sumRemuneration = increaseRemunerationRepository.calcAddFeeByOfferId(entity.getId(), messageId);
                    long calcFee = (long) (entity.getAddFee() != null ? entity.getAddFee() : 0) + (sumRemuneration != null ? sumRemuneration : 0) + (long) entity.getJob().getAppearanceFee();
                    calcDto.add(new CalcAddFeeDto(
                            calcFee,
                            entity.getId()
                    ));
                }
            }
            SettlementOrder order = settlementOrderRepository.findById(offer.getSettlementOrderId()).orElse(null);
            List<IncreaseRemuneration> remunerationList = increaseRemunerationRepository.findCompletedAddFeeByOfferIdAndMessageId(offerId, messageId);
            return new Culculator(settlementConfigStatus.get()).updateExecute(offer.getJob(), addFee, remuneration.getIncreaseType(), remunerationList, offer, null, calcDto, order.getMatchingCommissionFreeCount());
        }

        private SettlementOrderDto updateCalculateJobByRemunerationId(long subscriberId, IncreaseRemuneration remuneration, long remunerationId) {
            Subscriber subscriber = subscriberRepository.findById(subscriberId).orElse(null);
            //初回決済時に決済したsubscriber一覧を取得
            List<Subscriber> list = new ArrayList<>();
            if(subscriber.getSettlementOrderId() != null){
                list = subscriberRepository.findBySettlementOrderId(subscriber.getSettlementOrderId());
            }
            List<CalcAddFeeDto> calcDto = new ArrayList<>();
            //subscriber一覧にあるsubscriberかつ今回追加決済をするキャスト以外の現時点での報酬額を取得する。
            for(Subscriber entity : list){
                if(subscriberId != entity.getId()){
                    Long sumRemuneration = increaseRemunerationRepository.calcSubscriberAddFeeByRemunerationId(entity.getId(),remunerationId);
                    long calcFee = (long)(entity.getAddFee() != null ? entity.getAddFee() : 0) + (sumRemuneration != null ? sumRemuneration : 0) + (long)entity.getJob().getAppearanceFee();
                    calcDto.add(new CalcAddFeeDto(
                            calcFee,
                            entity.getId()
                    ));
                }
            }
            SettlementOrder order = null;
            if(subscriber.getSettlementOrderId() != null){
                order = settlementOrderRepository.findById(subscriber.getSettlementOrderId()).orElse(null);
            }
            List<IncreaseRemuneration> remunerationList = increaseRemunerationRepository.findCompletedAddFeeBySubscriberIdAndRemunerationId(subscriberId,remunerationId);
            return new Culculator(settlementConfigStatus.get()).updateExecute(subscriber.getJob(), remuneration.getAddFee(), remuneration.getIncreaseType(), remunerationList, null, subscriber, calcDto, (order != null ? order.getMatchingCommissionFreeCount() : 0));
        }

        private SettlementOrderDto updateCalculateOfferByRemunerationId(long offerId, IncreaseRemuneration remuneration, long remunerationId) {
            int addFee = remuneration.getAddFee();
            Offer offer = offerRepository.findById(offerId).orElse(null);
            //初回決済時に決済したoffer一覧を取得
            List<Offer> list = new ArrayList<>();
            if (offer.getSettlementOrderId() != null) {
                list = offerRepository.findBySettlementOrderId(offer.getSettlementOrderId());
            }
            List<CalcAddFeeDto> calcDto = new ArrayList<>();
            //offer一覧にあるofferかつ今回追加決済をするキャスト以外の現時点での報酬額を取得する。
            for (Offer entity : list) {
                if (offerId != entity.getId()) {
                    Long sumRemuneration = increaseRemunerationRepository.calcOfferAddFeeByRemunerationId(entity.getId(), remunerationId);
                    long calcFee = (long) (entity.getAddFee() != null ? entity.getAddFee() : 0) + (sumRemuneration != null ? sumRemuneration : 0) + (long) entity.getJob().getAppearanceFee();
                    calcDto.add(new CalcAddFeeDto(
                            calcFee,
                            entity.getId()
                    ));
                }
            }
            SettlementOrder order = null;
            if (offer.getSettlementOrderId() != null) {
                order = settlementOrderRepository.findById(offer.getSettlementOrderId()).orElse(null);
            }
            List<IncreaseRemuneration> remunerationList = increaseRemunerationRepository.findCompletedAddFeeByOfferIdAndRemunerationId(offerId, remunerationId);
            return new Culculator(settlementConfigStatus.get()).updateExecute(offer.getJob(), addFee, remuneration.getIncreaseType(), remunerationList, offer, null, calcDto, (order != null ? order.getMatchingCommissionFreeCount() : 0));
        }

        /**
         * 受注処理実行
         * @throws MessagingException
         */
        private SettlementOrderDto execute(AuthUserDto auth) throws MessagingException {
            try{
                validateOrder();
            }catch(GCSException e){
                return null;
            }
            isEmailFlgForIncrease = false;
            isEmailFlg = false;
            settlementOrderDto = saveOrder();
            if(this.job != null && ListUtils.isEmpty(offerList)){
            	updateSubscriber(settlementOrderDto.getId());
            }

            boolean isSentToClient = false;
            if(!ListUtils.isEmpty(offerList)){
                //updateOffer(settlementOrderDto.getId());
                for(Offer offer : offerList){
                    databaseService.changeOfferStatus(offer.getId(), (byte)10, settlementOrderDto.getId());
                    if(offer.isIncreaseFlag() != null){
                        isEmailFlgForIncrease = true;
                    }else{
                        isEmailFlg = true;
                    }
                    if(offer.getUserByReceiverId().getEmail() != null){
                        // 指名案件 選考結果のお知らせ通知
                        Model model = databaseService.getModel( offer.getUserByReceiverId().getId() );
                        if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), JOB_SETTLEMENT_MESSAGE);
                        //mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【CLOUDCASTING】選考結果＜合格＞のお知らせ", mailMessageService.subscriberPassMessage(offer.getUserByReceiverId().getName(), offer.getUserBySubmitterId().getName(), offer.getJob().getJobName(), offer.getJob().getWorkStartDatetime()));
                        sendMailToCastByOffer(this.job, offer, offer.getUserByReceiverId().getEmail());
                    }else{
                        // 指名案件 ステータス更新通知
                        User organizer = databaseService.getTalent(offer.getUserByReceiverId().getId()).getUserByOrganizerId();
                        //mailerService.sendMail(organizer.getEmail(), "【CLOUDCASTING】オファーのステータスが更新されました", mailMessageService.offerStatusChangeToTalent(offer.getUserBySubmitterId().getName(), organizer.getName()));
                        sendMailToCastByOffer(this.job, offer, organizer.getEmail());
                    }

                    /* システムからのステータス変更通知（クライアント宛） */
                    Message fromSystemToClient = new Message(
                        offer,
                        0,
                        (byte)-1,
                        new Date(),
                        0,
                        (byte)-1,
                        OfferStatus.getSystemMessageToClientByOfferStatus((byte) 10) + SETTLEMENT_SYSTEM_MESSAGE,
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte)1,
                        null,
                        null
                    );
                    databaseService.saveMessage(fromSystemToClient);

                    /* システムからのステータス変更通知（キャスト宛） */
                    Message fromSystemToCast = new Message(
                        offer,
                        0,
                        (byte)-1,
                        new Date(),
                        0,
                        (byte)-1,
                        OfferStatus.getSystemMessageToClientByOfferStatus((byte) 10) + SETTLEMENT_SYSTEM_MESSAGE,
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte)2,
                        null,
                        null
                    );
                    databaseService.saveMessage(fromSystemToCast);

                    String autoMessage = offer.getJob().getOfferItem().getSettlementCompleteAutoMessage();
                    Byte receiverType = offer.getJob().getOfferItem().getReceiverType();
                    Long receiverId = null;
                    if(Objects.isNull(receiverType)) {
                        receiverType = 0;
                    }
                    if(receiverType == 1) {
                        receiverId = offer.getJob().getClientId();
                    } else if (receiverType == 2) {
                        receiverId = offer.getTalent().getUserId();
                    } else if (receiverType == 0) {
                        receiverId = 0L;
                    }

                    //Nullでなければメッセージ送信
                    if(StringUtils.isEmpty(autoMessage)) continue;

                    /* システムからの自動メッセージ */
                    Message autoMessageFromSystem = new Message(
                        offer,
                        0,
                        (byte)0,
                        new Date(),
                        receiverId,
                        receiverType,
                        autoMessage,
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte)0,
                        null,
                        null
                    );
                    databaseService.saveMessage(autoMessageFromSystem);

                    String subdomain = "";
                    String allianceName = "";
                    String helpEmail = "";
                    //client infor;
                    User client = userRepository.getOne(offer.getJob().getClientId());
                    //cast infor
                    User cast = userRepository.getOne(offer.getTalent().getUserId());
                    //setting to client
                    if (isSentToClient == false && Objects.nonNull(autoMessage) && Objects.nonNull(receiverType) && receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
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
                        isSentToClient = true;
                    }
                    //setting to cast
                    if (Objects.nonNull(autoMessage) && Objects.nonNull(receiverType) && receiverType == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
                        //send Line to cast
                        Model model = modelRepository.getOne(offer.getTalent().getUserId());
                        if (model.getSns() != null && model.getSns().getLineAccessToken() != null)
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
            }
            if(this.offer != null){
            	databaseService.changeOfferStatus(this.offer.getId(), (byte)10, settlementOrderDto.getId());

            	if(this.offer.getUserByReceiverId().getEmail() != null){
                    // 募集案件 選考結果のお知らせ通知
                    Model model = databaseService.getModel( offer.getUserByReceiverId().getId() );
                    if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), JOB_SETTLEMENT_MESSAGE);
        			//mailerService.sendMail(this.offer.getUserByReceiverId().getEmail(), "【CLOUDCASTING】選考結果＜合格＞のお知らせ", mailMessageService.subscriberPassMessage(this.offer.getUserByReceiverId().getName(), this.offer.getUserBySubmitterId().getName(), this.offer.getJob().getJobName(), this.offer.getJob().getWorkStartDatetime()));
                    sendMailToCastByOffer(this.job, this.offer, offer.getUserByReceiverId().getEmail());
            	}else{
                    // 募集案件 ステータス更新通知
            		User organizer = databaseService.getTalent(this.offer.getUserByReceiverId().getId()).getUserByOrganizerId();
                	//mailerService.sendMail(organizer.getEmail(), "【CLOUDCASTING】オファーのステータスが更新されました", mailMessageService.offerStatusChangeToTalent(this.offer.getUserBySubmitterId().getName(), organizer.getName()));
                    sendMailToCastByOffer(this.job, this.offer, organizer.getEmail());
                }
            }
            if(settlementOrderDto.getJob() != null){
                Job jobEntity = jobRepository.findById(settlementOrderDto.getJob().getId()).orElse(null);
                jobEntity.setReportFlag((byte) 0);
                jobRepository.save(jobEntity);
            }
            if (form.getCredit() != null && settlementOrderDto.getInvoiceAmount() > 0) {
                // エラーが発生した場合はトランザクションのロールバックが行われるが、
                // 外部サービスにアクセスするため、クレジット処理はロールバックされない。
                // クレジット処理が成功した場合は必ず処理自体が成功するようにするため、
                // 最後に実行する。
                credit();
            }
            // 決済後サンクスメール送信
            User user = databaseService.getUser(settlementOrderDto.getJob().getClientId());
            Client client = databaseService.getClient(settlementOrderDto.getJob().getClientId());
           
            //clientがallianceかどうか判定
            String subdomain ="";
            String allianceName = "";
            String helpEmail = "";
            Long allianceId = user.getAllianceId();;
            if(allianceId != null){
                Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
                if(clientAlliance.isPresent()){
                    subdomain = clientAlliance.get().getSubdomain();
                    allianceName = clientAlliance.get().getName();
                    helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
                }
            }

            if(isEmailFlg){
                // 案件決済完了 メール通知(Client宛)
                String emailTitle = "決済完了｜クラウドキャスティング｜ご利用内容をご確認ください";
                byte typeId = user.getTypeId();
                
                if(StringUtils.isNotEmpty(subdomain)){
                    mailerService.sendMail(
                        user.getEmail(),
                        emailTitle,
                        mailMessageService.settlementThanksMailMessageAlliance(
                            settlementOrderDto,
                            client,
                            user.getName(),
                            subdomain
                        )
                    );
                }else{
                    mailerService.sendMail(
                        user.getEmail(),
                        emailTitle,
                        mailMessageService.settlementThanksMailMessage(
                            settlementOrderDto,
                            client,
                            user.getName()
                        )
                    );
                }
            }

            if(isEmailFlgForIncrease){
                // 増額申請決済完了 メール通知(Client宛)
                String emailTitle = "決済完了｜クラウドキャスティング｜増額申請の決済が完了しました";
                byte typeId = user.getTypeId();

                if(StringUtils.isNotEmpty(subdomain)){
                    // Allianceの場合
                    mailerService.sendMail(
                        user.getEmail(),
                        emailTitle,
                        mailMessageService.madePaymentIncreaseRemunerationAllianceMessage(
                            user.getName(),
                            subdomain,
                            helpEmail,
                            allianceName
                        )
                    );
                }else if(typeId == 8){
                    // Agentの場合
                    mailerService.sendMail(
                        user.getEmail(),
                        emailTitle,
                        mailMessageService.madePaymentIncreaseRemunerationAgentMessage(
                            user.getName()
                        )
                    );
                }else if(typeId == 3){
                    // プロダクションの場合
                    mailerService.sendMail(
                        user.getEmail(),
                        emailTitle,
                        mailMessageService.madePaymentIncreaseRemunerationProductionMessage(
                            user.getName()
                        )
                    );
                }else{
                    // Clientの場合
                    mailerService.sendMail(
                        user.getEmail(),
                        emailTitle,
                        mailMessageService.madePaymentIncreaseRemunerationClientMessage(
                            user.getName()
                        )
                    );
                }
            }
            sendMessageToCast(auth);

            return settlementOrderDto;
        }

        public void sendMessageNoticeMailToClient(String subdomain, String allianceName, String helpEmail, User user, boolean isSendEmailToClient, byte typeId) throws MessagingException {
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

        /**
         * 受注処理実行
         * @throws MessagingException
         */
        private SettlementOrderDto executeUpdateFee(IncreaseRemuneration increaseRemuneration,SettlementOrderDto dto,CreditCardForm credit) throws MessagingException {
            this.settlementOrderDto = dto;
            if (credit.getToken() != null && settlementOrderDto.getInvoiceAmount() > 0) {
                // エラーが発生した場合はトランザクションのロールバックが行われるが、
                // 外部サービスにアクセスするため、クレジット処理はロールバックされない。
                // クレジット処理が成功した場合は必ず処理自体が成功するようにするため、
                // 最後に実行する。
                creditUpdateFee(credit.getToken());
            }
            return settlementOrderDto;
        }

        /**
         * Order 保存
         */
        private SettlementOrderDto saveOrder() {
            byte paymentType;
            byte accountType;
            System.out.println("保存");
            // 支払い方法・アカウントタイプ設定
            if(this.job != null){
                System.out.println(form.getJobId());
                paymentType = this.job.getClient().getSettlement().getPaymentType();
                accountType = this.job.getClient().getSettlement().getAccountType();
            }else{
                System.out.println(this.offer.getId());
                paymentType = this.offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getPaymentType();
                accountType = this.offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType();
            }
            settlementOrderDto = new SettlementOrderDto(
                    null,
                    "",
                    this.job != null ? new JobDto(this.job) : null,
                    this.offer != null ? new OfferDto(this.offer) : null,
                    settlementOrderDto.getInvoiceAmount(),
                    settlementOrderDto.getRemuneration(),
                    settlementOrderDto.getConsumptionTaxCost(),
                    settlementOrderDto.getSonyPaymentCost(),
                    settlementOrderDto.getMatchingCommissionCost(),
                    settlementOrderDto.getCount(),
                    now,
                    this.job.getClient().getUser().getTypeId() != Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID ? (byte)1 : (byte)2,
                    "",
                    form.getCredit() != null ? form.getCredit().getCreditCompanyName() : null,
                    accountType,
                    paymentType,
                    now,
                    null,
                    null,
                    (byte)0,
                    settlementOrderDto.getMatchingCommissionFreeCount(),
                    settlementOrderDto.getAddFeeTotal(),
                    settlementOrderDto.getOverMatchingCommissionCost(),
                    null,
                    null,
                    null,
                    null,
                    false,
                    settlementOrderDto.getConsumptionTax(),
                    IncreaseRemunerationType.INCREASE_FEE.getTypeNumber()
            );
            return databaseService.addSettlementOrder(settlementOrderDto, false);
        }

        /**
         * 応募者決済フラグ更新処理
         */
        private void updateSubscriber(long orderId) {
            List<Long> subscriberIds = subscriberList.stream().map(Subscriber::getId).collect(Collectors.toList());
            List<Subscriber> subscriberSaveList = subscriberRepository.findAllForUpdate(subscriberIds);
            final boolean[] isSentToClient = {false};
               subscriberSaveList.stream().forEach(subscriber -> {
                   try {
                       setUpdateSubscriber(subscriber, this.job.getClient().getSettlement().getAccountType(), orderId);

                       String autoMessage = subscriber.getJob().getOfferItem().getSettlementCompleteAutoMessage();
                       Byte receiverType = subscriber.getJob().getOfferItem().getReceiverType();
                       String subdomain = "";
                       String allianceName = "";
                       String helpEmail = "";
                       //client infor;
                       User client = userRepository.findClientBySubscriberId(subscriber.getId());
                       //cast infor
                       User cast = userRepository.findCastBySubscriberId(subscriber.getId());
                       //setting to client
                       if (isSentToClient[0] == false && Objects.nonNull(autoMessage) && Objects.nonNull(receiverType) && receiverType == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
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
                           isSentToClient[0] = true;
                       }
                       //setting to cast
                       if (Objects.nonNull(autoMessage) && Objects.nonNull(receiverType) && receiverType == Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID) {
                           //send Line to cast
                           Model model = modelRepository.getOne(cast.getId());
                           if (model.getSns() != null && model.getSns().getLineAccessToken() != null)
                               lineNotify.callEvent(
                                       model.getSns().getLineAccessToken(),
                                       Constants.Line.LineNotification);
                           //send mail
                           mailerService.sendMail(
                                   cast.getEmail(),
                                   "【クラウドキャスティング】新しいメッセージを受信しました",
                                   mailMessageService.getClientMessage(cast.getName(), client.getName()));
                       }
                       if(subscriber.isIncreaseFlag() != null){
                            isEmailFlgForIncrease = true;
                        }else{
                            isEmailFlg = true;
                       }
                   } catch (MessagingException e) {
                       e.printStackTrace();
                   }
               });
            subscriberRepository.saveAll(subscriberSaveList);
        }

        /**
         * Send complete settlement mail to subscriber
         * @param subscriber
         */
        private void sendMailToCastBySubscriber(Subscriber subscriber) {
            String mailMessage;
            try {
                mailMessage = mailMessageService.getCompletedSettlementJobMailForCast(subscriber.getJob(), subscriber.getNickname());
            } catch (Exception e) {
                e.printStackTrace();
                throw e;
            }
            try {
                String email = databaseService.getEmailSubscriber(subscriber.getId());
                if(!StringUtils.isEmpty(email)) {
                    mailerService.sendMail(email, String.format("【要保存】クラウドキャスティング個別契約成立のご案内｜%s", BigIntObfuscator.obfuscateForJobId(subscriber.getJob().getId(), subscriber.getJob().getJobType())), mailMessage);
                }
            } catch (MessagingException e) {
                e.printStackTrace();
            }
        }

        /**
         * Send complete settlement mail to cast
         * @param job
         * @param offer
         * @param email
         */
        private void sendMailToCastByOffer(Job job, Offer offer, String email) {

            String mailMessage;
            try {
                mailMessage = mailMessageService.getCompletedSettlementJobMailForCast(job, offer.getUserByReceiverId().getName());
            } catch (Exception e) {
                e.printStackTrace();
                throw e;
            }

            try {
                mailerService.sendMail(email, String.format("【要保存】クラウドキャスティング個別契約成立のご案内｜%s", BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType())), mailMessage);
            } catch (MessagingException e) {
                e.printStackTrace();
            }
        }

        private void setUpdateSubscriber(Subscriber subscriber, Byte accountType, long orderId) throws MessagingException {

            //案件に紐付いたクライアントが従量でありカード決済となっているアカウントか判定
            if(accountType == Constants.ClientSettlement.AccountType.PAYPER.get() && subscriber.getJob().getClient().getSettlement().getPaymentType() == Constants.ClientSettlement.PaymentType.CARD.get()){
                subscriber.setSettlementStatus(Constants.Subscriber.SettlementStatus.SETTLEMENT_AFTER.get());
            }else{
                subscriber.setSettlementStatus(Constants.Subscriber.SettlementStatus.PASS_AFTER.get());
            }
            subscriber.setSettlementOrderId(orderId);
            if(subscriber.getModel().getSns() != null)lineNotify.callEvent(subscriber.getModel().getSns().getLineAccessToken(),JOB_SETTLEMENT_MESSAGE);
            //mailerService.sendMail(subscriber.getEmail(), "【CLOUDCASTING】選考結果＜合格＞のお知らせ", mailMessageService.subscriberPassMessage(subscriber.getNickname(), subscriber.getJob().getClientName(), subscriber.getJob().getJobName(), subscriber.getJob().getWorkStartDatetime()));
            String email = databaseService.getEmailSubscriber(subscriber.getId());
            if (!StringUtils.isEmpty(email)) {
                sendMailToCastBySubscriber(subscriber);
            }

            /* システムからのステータス変更通知（クライアント宛） */
            Message fromSystemToClient = new Message(
                subscriber,
                0,
                (byte)-1,
                new Date(),
                0,
                (byte)-1,
                SubscriberStatus.getStatusTextMessageSystemClient((byte) 2, (byte) 1) + SETTLEMENT_SYSTEM_MESSAGE,
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)1,
                null,
                null
            );
            databaseService.saveMessage(fromSystemToClient);

            /* システムからのステータス変更通知（キャスト宛） */
            Message fromSystemToCast = new Message(
                subscriber,
                0,
                (byte)-1,
                new Date(),
                0,
                (byte)-1,
                SubscriberStatus.getStatusTextMessageSystemClient((byte) 2, (byte) 1) + SETTLEMENT_SYSTEM_MESSAGE,
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)2,
                null,
                null
            );
            databaseService.saveMessage(fromSystemToCast);

            String autoMessage = subscriber.getJob().getOfferItem().getSettlementCompleteAutoMessage();
            Byte receiverType = subscriber.getJob().getOfferItem().getReceiverType();
            Long receiverId = null;
            if(Objects.isNull(receiverType)) {
                receiverType = 0;
            }
            if(receiverType == 1) {
                receiverId = subscriber.getJob().getClientId();
            } else if (receiverType == 2) {
                receiverId = subscriber.getModelId();
            } else if (receiverType == 0) {
                receiverId = 0L;
            }
            //Nullでなければメッセージ送信
            if(StringUtils.isEmpty(autoMessage)) return;

            /* システムからの自動メッセージ送信 */
            Message autoMessageFromSystem = new Message(
                subscriber,
                0,
                (byte)0,
                new Date(),
                receiverId,
                receiverType,
                autoMessage,
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)0,
                null,
                null
            );
            databaseService.saveMessage(autoMessageFromSystem);

//            mailToSendService.sendMailNotificationWithSubscriber(subscriber, autoMessage, receiverType);
        }

        /**
         * 決済時指名オファーステータス&決済フラグ更新処理
         */
        private void updateOffer(long orderId) {
            List<Long> offerIds = offerList.stream().map(Offer::getId).collect(Collectors.toList());
            List<Offer> offerSaveList = offerRepository.findAllForUpdate(offerIds);
            offerSaveList.stream().forEach(offer -> setUpdateOffer(offer, this.job.getClient().getSettlement().getAccountType(),orderId));
            offerRepository.saveAll(offerSaveList);
        }

        private void setUpdateOffer(Offer offer, Byte accountType, long orderId) {
            if(accountType == Constants.ClientSettlement.AccountType.PAYPER.get() && offer.getJob().getClient().getSettlement().getPaymentType() == Constants.ClientSettlement.PaymentType.CARD.get()){
                offer.setSettlementStatus(Constants.Subscriber.SettlementStatus.SETTLEMENT_AFTER.get());
            }else{
                offer.setSettlementStatus(Constants.Subscriber.SettlementStatus.PASS_AFTER.get());
            }
            offer.setSettlementOrderId(orderId);
            offer.setStatus((byte)10);
        }

        private void validateOrder() {

            // バリデート
            // 決済可能か判定
            if(job != null && ListUtils.isEmpty(subscriberList) && ListUtils.isEmpty(offerList)){
                 throw new GCSException("決済を行える応募者がいません");
            }

            // 決済済か判定
            if (offer != null) {
                int count = settlementOrderRepository.countByOfferId(offer.getId());
                if(count > 0){
                    throw new GCSException("既に決済処理が完了しています");
                }
            }

            // 案件 or オファー 存在確認
            if (job == null && offer == null) {
                throw new GCSException("案件またはオファーが見つけられません。");
            }
        }

        /**
         * クレジット処理
         */
        private void credit() {
            CreditCardAuthDto card = new CreditCardAuthDto(
                    form.getCredit().getToken(),
                    settlementOrderDto.getInvoiceAmount(),
                    settlementOrderDto.getId()
            );

            creditService.auth(card);
            LocalDate localNow = LocalDate.now();
            try{
                CreditCardCaptureDto cardCapture = new CreditCardCaptureDto(
                    settlementOrderDto.getId(),
                    localNow
                );
                creditService.capture(cardCapture);
            }catch(GCSCreditServiceException e){
                CreditCardDeleteDto cardCapture = new CreditCardDeleteDto(
                    settlementOrderDto.getId()
                );
                creditService.delete(cardCapture);
            }
        }

        /**
         * クレジット処理
         */
        private void creditUpdateFee(String token) {
            CreditCardAuthDto card = new CreditCardAuthDto(
                    token,
                    settlementOrderDto.getInvoiceAmount(),
                    settlementOrderDto.getId()
            );

            creditService.auth(card);
            LocalDate localNow = LocalDate.now();
            try{
                CreditCardCaptureDto cardCapture = new CreditCardCaptureDto(
                    settlementOrderDto.getId(),
                    localNow
                );
                creditService.capture(cardCapture);
            }catch(GCSCreditServiceException e){
                CreditCardDeleteDto cardCapture = new CreditCardDeleteDto(
                    settlementOrderDto.getId()
                );
                creditService.delete(cardCapture);
            }
        }

        private void sendMessageToCast(AuthUserDto auth) throws MessagingException {
            if (Objects.nonNull(subscriberList)) {
                for (Subscriber subscriber : subscriberList) {
                    if (Objects.nonNull(subscriber.getJob().getSnsCheckOptionBeforePosting())
                            && subscriber.getJob().getSnsCheckOptionBeforePosting() == (byte) 1) {
                        Long modelId = subscriber.getModelId();
                        sendMessageService.sendMessageToCastFromAdmin(
                                subscriber.getJob().getId(),
                                modelId,
                                String.format(DETAILED_CAST_POST_INFO_URL,
                                        "job", subscriber.getId()),
                                PAYMENT_SUCCESSFUL_MESSAGE,
                                PAYMENT_COMPLETED_FOR_OFFER_MESSAGE);
                        if(!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId) && !StringUtils.isEmpty(mapCastInfo.get(modelId))) {
                            String email = mapCastInfo.get(modelId);
                            if(!StringUtils.isEmpty(email)) {
                                mailerService.sendMail(email, "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(subscriber.getNickname(), auth.getUser().getName()));
                            }
                        }
                    }
                }

            } else {
                for (Offer offer : offerList) {
                    if (Objects.nonNull(offer.getJob().getSnsCheckOptionBeforePosting())
                            && offer.getJob().getSnsCheckOptionBeforePosting() == (byte) 1) {
                        sendMessageService.sendMessageToCastFromAdmin(
                                offer.getJob().getId(),
                                offer.getUserByReceiverId().getId(),
                                String.format(DETAILED_CAST_POST_INFO_URL,
                                        "offer", offer.getId()),
                                PAYMENT_SUCCESSFUL_MESSAGE,
                                PAYMENT_COMPLETED_FOR_OFFER_MESSAGE);
                        if(!StringUtils.isEmpty(offer.getUserByReceiverId().getEmail())) {
                            mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(offer.getUserByReceiverId().getName(), auth.getUser().getName()));
                        }
                    }
                }
            }

        }

        private class Culculator{

            public SettlementConfig settlementConfig;

            public Culculator(byte status){
                this.settlementConfig = settlementConfigRepository.limitOneByStatusOrderByStartDatetimeAndIdDesc(status);
            }


            /**
             * 募集案件の決済金額計算処理を行う
             *
             * @param job 決済する案件情報
             * @param subscriberList 決済対象の応募者情報リスト
             * @param usedFreeCount この案件で既に使用済みのシステム手数料無料枠の人数
             */
            private SettlementOrderDto execute(Job job, List<Subscriber> subscriberList, long usedFreeCount,boolean reCalculateFlag){
                // 決済人数
                int count = subscriberList.size();
                // システム手数料無料分の残り人数
                int remainFreeCount = 0;
                // 今回の決済で使用する無料人数(計算用)
                int useFreeCount = 0;

                // 今回の決済で使用できる無料人数を計算
                if (job.getPassLevel()!=null && job.getPassLevel()!=0) {
                    remainFreeCount = job.getPassLevel() - (int)usedFreeCount;
                }

                // システム手数料無料分の残り人数が0超過の場合
                if(remainFreeCount > 0) {
                    // システム手数料無料分の残り人数が決済人数よりも多ければ
                    if(remainFreeCount >= count) {
                        useFreeCount = count;
                    } else {
                        useFreeCount = remainFreeCount;
                    }
                }

                if(reCalculateFlag){
                    useFreeCount = (int)usedFreeCount;
                }

                // システム手数料無料は報酬価格の低いキャストから適用するため、
                // subscriberListを報酬価格の昇順でソートする
                subscriberList.sort(
                        (a, b) -> (a.getAddFee() == null ? job.getAppearanceFee() : a.isIncreaseFlag() == true ? job.getAppearanceFee() + a.getAddFee() : job.getAppearanceFee() - a.getAddFee())
                                - (b.getAddFee() == null ? job.getAppearanceFee() : b.isIncreaseFlag() == true ? job.getAppearanceFee() + b.getAddFee() : job.getAppearanceFee() - b.getAddFee()));

                SettlementOrderDto settlement;

                if (job.getClient().getUser().getTypeId() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
                        || job.getClient().getUser().getTypeId() == Constants.Common.AccountType.AGENCY_ACCOUNT_ID) {
                    // enterprise用
                    settlement = calculateModelEnterprise(job.getAppearanceFee(), count, useFreeCount);
                } else {
                    // システム手数料無料を考慮しない一人あたりの金額を計算
                    settlement = calculateModel(job.getAppearanceFee(), count, useFreeCount);
                }
                // 四捨五入時の丸め指定（小数点以下切り捨て）
                int point = BigDecimal.ROUND_DOWN;
                // 小数第１位で四捨五入する指定
                int pointPosition = 0;

                // 基本報酬合計
                BigDecimal subTotal = BigDecimal.ZERO;
                // 追加報酬合計
                BigDecimal addFeeTotal = BigDecimal.ZERO;
                // 今回の決済のシステム手数料の合計
                BigDecimal totalMatchingCommissionCost = BigDecimal.ZERO;
                // 報酬増額後の追加システム手数料合計
                BigDecimal overMatchingCommissionCost = BigDecimal.ZERO;

                // 消費税額合計
                BigDecimal consumptionTaxCost = BigDecimal.ZERO;
                // 総請求額
                BigDecimal invoiceAmount = BigDecimal.ZERO;

                // 今回のシステム手数料無料人数
                int matchingCommissionFreeCount = useFreeCount;
                // ソニペ手数料合計
                int sonyPaymentCost = 0;

                // 基本報酬のシステム手数料を算出
                BigDecimal basicMatchingCommissionCost = BigDecimal.ZERO;

                // プロダクションでもエージェントでもない場合、基本報酬のシステム手数料を算出
                if (job.getClient().getUser().getTypeId() != Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
                        && job.getClient().getUser().getTypeId() != Constants.Common.AccountType.AGENCY_ACCOUNT_ID) {

                    if (new BigDecimal(job.getAppearanceFee()).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                        // 基本報酬が10万円を超える場合は、基本報酬の10%
                        basicMatchingCommissionCost = new BigDecimal(job.getAppearanceFee()).multiply(new BigDecimal(this.settlementConfig.getMatchingCommissionOffer2())).setScale(pointPosition, point);
                    } else {
                        // 基本報酬が10万円以下の場合は、10000円
                        basicMatchingCommissionCost = new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1());
                    }
                }

                // 各合計金額計算処理
                for (Subscriber subscriber : subscriberList) {
                    // 基本報酬を基本報酬合計に加算
                    subTotal = subTotal.add(new BigDecimal(job.getAppearanceFee()));
                    // 追加報酬がある場合
                    if (subscriber.getAddFee() != null) {
                        // 追加報酬が増額の場合
                        if (subscriber.isIncreaseFlag()) {
                            // 追加報酬を追加報酬合計に加算
                            addFeeTotal = addFeeTotal.add(new BigDecimal(subscriber.getAddFee()));
                            // 基本報酬＋追加報酬が10万円を超える場合
                            if (new BigDecimal(job.getAppearanceFee()).add(new BigDecimal(subscriber.getAddFee())).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 報酬増額後のシステム手数料を算出
                                    BigDecimal matchingCommissionCost = (new BigDecimal(job.getAppearanceFee())
                                            .add(new BigDecimal(subscriber.getAddFee())))
                                            .multiply(new BigDecimal(this.settlementConfig.getMatchingCommissionOffer2()));
                                    // 報酬増額後のシステム手数料を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                    // 報酬増額後の追加システム手数料を算出して加算（報酬増額後のシステム手数料－基本報酬のシステム手数料）
                                    overMatchingCommissionCost = overMatchingCommissionCost.add(matchingCommissionCost.subtract(basicMatchingCommissionCost));
                                }
                            // 基本報酬＋追加報酬が10万円以下の場合
                            } else {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 10万円以下の場合は、システム手数料1万円
                                    BigDecimal matchingCommissionCost = new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1());
                                    // システム手数料1万円を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                }
                            }
                        // 追加報酬が減額の場合
                        } else {
                            // 追加報酬を追加報酬合計から減算
                            addFeeTotal = addFeeTotal.subtract(new BigDecimal(subscriber.getAddFee()));
                            // 基本報酬－追加報酬が10万円を超える場合
                            if (new BigDecimal(job.getAppearanceFee()).subtract(new BigDecimal(subscriber.getAddFee())).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 報酬増額後のシステム手数料を算出
                                    BigDecimal matchingCommissionCost = (new BigDecimal(job.getAppearanceFee())
                                            .subtract(new BigDecimal(subscriber.getAddFee())))
                                            .multiply(new BigDecimal(this.settlementConfig.getMatchingCommissionOffer2()));
                                    // 報酬増額後のシステム手数料を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                    // 報酬増額後の追加システム手数料を算出して加算（報酬増額後のシステム手数料－基本報酬のシステム手数料）
                                    overMatchingCommissionCost = overMatchingCommissionCost.add(matchingCommissionCost.subtract(basicMatchingCommissionCost));
                                }
                            // 基本報酬－追加報酬が10万円以下の場合
                            } else {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 10万円以下の場合は、システム手数料1万円
                                    BigDecimal matchingCommissionCost = new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1());
                                    // システム手数料1万円を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                    // 報酬増額後の追加システム手数料を算出して加算（報酬増額後のシステム手数料－基本報酬のシステム手数料）
                                    overMatchingCommissionCost = overMatchingCommissionCost.add(matchingCommissionCost.subtract(basicMatchingCommissionCost));
                                }
                            }
                        }
                    // 追加報酬がない場合
                    } else {
                        // 基本報酬が10万円を超える場合
                        if (new BigDecimal(job.getAppearanceFee()).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                            if (useFreeCount > 0) {
                                // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                // システム手数料無料人数を-1
                                useFreeCount--;
                            } else {
                                // 基本報酬のシステム手数料を加算
                                totalMatchingCommissionCost = totalMatchingCommissionCost.add(basicMatchingCommissionCost);
                            }
                        } else {
                            if (useFreeCount > 0) {
                                // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                // システム手数料無料人数を-1
                                useFreeCount--;
                            } else {
                                // 基本報酬のシステム手数料を加算
                                totalMatchingCommissionCost = totalMatchingCommissionCost.add(basicMatchingCommissionCost);
                            }
                        }
                    }
                }

                // 消費税額合計を計算（(基本報酬合計 + 追加報酬合計 + システム手数料合計) * 税率）
                consumptionTaxCost = (subTotal.add(addFeeTotal).add(totalMatchingCommissionCost))
                        .multiply(new BigDecimal(this.settlementConfig.getConsumptionTax())).setScale(pointPosition, point);
                // 総請求額を計算（基本報酬合計 + 追加報酬合計 + システム手数料合計 + 消費税額合計）
                invoiceAmount = subTotal.add(addFeeTotal).add(totalMatchingCommissionCost).add(consumptionTaxCost);
                // ソニペ手数料合計を計算
                sonyPaymentCost = invoiceAmount.multiply(new BigDecimal(this.settlementConfig.getTaxSonyPayment())).setScale(pointPosition, point).intValue();

                // SettlementOrderDtoにセット
                settlement.setSubtotal(subTotal.intValue());
                settlement.setAddFeeTotal(addFeeTotal.longValue());
                settlement.setConsumptionTaxCost(consumptionTaxCost.intValue());
                settlement.setInvoiceAmount(invoiceAmount.intValue());
                settlement.setOverMatchingCommissionCost(overMatchingCommissionCost.intValue());
                settlement.setCount(count);
                settlement.setMatchingCommissionFreeCount(matchingCommissionFreeCount);
                settlement.setSonyPaymentCost(sonyPaymentCost);
                return settlement;
            }

            /**
             * 指名案件の決済金額計算処理を行う
             *
             * @param job 決済する案件情報
             * @param offerList 決済対象の指名者情報リスト
             * @param usedFreeCount この案件で既に使用済みのシステム手数料無料枠の人数
             */
            private SettlementOrderDto executeByOffer(Job job, List<Offer> offerList, long usedFreeCount,boolean reCalculateFlag){
                // 決済人数
                int count = offerList.size();
                // システム手数料無料分の残り人数
                int remainFreeCount = 0;
                // 今回の決済で使用する無料人数(計算用)
                int useFreeCount = 0;

                // 今回の決済で使用できる無料人数を計算
                if (job.getPassLevel()!=null && job.getPassLevel()!=0) {
                    remainFreeCount = job.getPassLevel() - (int)usedFreeCount;
                }

                // システム手数料無料分の残り人数が0超過の場合
                if(remainFreeCount > 0) {
                    // システム手数料無料分の残り人数が決済人数よりも多ければ
                    if(remainFreeCount >= count) {
                        useFreeCount = count;
                    } else {
                        useFreeCount = remainFreeCount;
                    }
                }

                if(reCalculateFlag){
                    useFreeCount = (int)usedFreeCount;
                }

                // システム手数料無料は報酬価格の低いキャストから適用するため、
                // offerListを報酬価格の昇順でソートする
                offerList.sort(
                        (a, b) -> (a.getAddFee() == null ? job.getAppearanceFee() : a.isIncreaseFlag() == true ? job.getAppearanceFee() + a.getAddFee() : job.getAppearanceFee() - a.getAddFee())
                                - (b.getAddFee() == null ? job.getAppearanceFee() : b.isIncreaseFlag() == true ? job.getAppearanceFee() + b.getAddFee() : job.getAppearanceFee() - b.getAddFee()));

                SettlementOrderDto settlement;
                if (job.getClient().getUser().getTypeId() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
                        || job.getClient().getUser().getTypeId() == Constants.Common.AccountType.AGENCY_ACCOUNT_ID) {
                    settlement = calculateModelEnterprise(job.getAppearanceFee(), count, useFreeCount);
                } else {
                    // システム手数料無料を考慮しない一人あたりの金額を計算
                    settlement = calculateModel(job.getAppearanceFee(), count, useFreeCount);
                }

                // 四捨五入時の丸め指定（小数点以下切り捨て）
                int point = BigDecimal.ROUND_DOWN;
                // 小数第１位で四捨五入する指定
                int pointPosition = 0;

                // 基本報酬合計
                BigDecimal subTotal = BigDecimal.ZERO;
                // 追加報酬合計
                BigDecimal addFeeTotal = BigDecimal.ZERO;
                // 今回の決済のシステム手数料の合計
                BigDecimal totalMatchingCommissionCost = BigDecimal.ZERO;
                // 報酬増額後の追加システム手数料合計
                BigDecimal overMatchingCommissionCost = BigDecimal.ZERO;

                // 消費税額合計
                BigDecimal consumptionTaxCost = BigDecimal.ZERO;
                // 総請求額
                BigDecimal invoiceAmount = BigDecimal.ZERO;

                // 今回のシステム手数料無料人数
                int matchingCommissionFreeCount = useFreeCount;
                // ソニペ手数料合計
                int sonyPaymentCost = 0;

                // 基本報酬のシステム手数料を算出
                BigDecimal basicMatchingCommissionCost = BigDecimal.ZERO;

                // プロダクションでもエージェントでもない場合、基本報酬のシステム手数料を算出
                if (job.getClient().getUser().getTypeId() != Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
                        && job.getClient().getUser().getTypeId() != Constants.Common.AccountType.AGENCY_ACCOUNT_ID) {
                    if (new BigDecimal(job.getAppearanceFee()).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                        // 基本報酬が10万円を超える場合は、基本報酬の10%
                        basicMatchingCommissionCost = new BigDecimal(job.getAppearanceFee()).multiply(new BigDecimal(this.settlementConfig.getMatchingCommissionOffer2())).setScale(pointPosition, point);
                    } else {
                        // 基本報酬が10万円以下の場合は、10000円
                        basicMatchingCommissionCost = new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1());
                    }
                }

                // 各合計金額計算処理
                for (Offer offer : offerList) {
                    // 基本報酬を基本報酬合計に加算
                    subTotal = subTotal.add(new BigDecimal(job.getAppearanceFee()));
                    // 追加報酬がある場合
                    if (offer.getAddFee() != null) {
                        // 追加報酬が増額の場合
                        if (offer.isIncreaseFlag()) {
                            // 追加報酬を追加報酬合計に加算
                            addFeeTotal = addFeeTotal.add(new BigDecimal(offer.getAddFee()));
                            // 基本報酬＋追加報酬が10万円を超える場合
                            if (new BigDecimal(job.getAppearanceFee()).add(new BigDecimal(offer.getAddFee())).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 報酬増額後のシステム手数料を算出
                                    BigDecimal matchingCommissionCost = (new BigDecimal(job.getAppearanceFee())
                                            .add(new BigDecimal(offer.getAddFee())))
                                            .multiply(new BigDecimal(this.settlementConfig.getMatchingCommissionOffer2()));
                                    // 報酬増額後のシステム手数料を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                    // 報酬増額後の追加システム手数料を算出して加算（報酬増額後のシステム手数料－基本報酬のシステム手数料）
                                    overMatchingCommissionCost = overMatchingCommissionCost.add(matchingCommissionCost.subtract(basicMatchingCommissionCost));
                                }
                            // 基本報酬＋追加報酬が10万円以下の場合
                            } else {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 10万円以下の場合は、システム手数料1万円
                                    BigDecimal matchingCommissionCost = new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1());
                                    // システム手数料1万円を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                }
                            }
                        // 追加報酬が減額の場合
                        } else {
                            // 追加報酬を追加報酬合計から減算
                            addFeeTotal = addFeeTotal.subtract(new BigDecimal(offer.getAddFee()));
                            // 基本報酬－追加報酬が10万円を超える場合
                            if (new BigDecimal(job.getAppearanceFee()).subtract(new BigDecimal(offer.getAddFee())).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 報酬増額後のシステム手数料を算出
                                    BigDecimal matchingCommissionCost = (new BigDecimal(job.getAppearanceFee())
                                            .subtract(new BigDecimal(offer.getAddFee())))
                                            .multiply(new BigDecimal(this.settlementConfig.getMatchingCommissionOffer2()));
                                    // 報酬増額後のシステム手数料を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                    // 報酬増額後の追加システム手数料を算出して加算（報酬増額後のシステム手数料－基本報酬のシステム手数料）
                                    overMatchingCommissionCost = overMatchingCommissionCost.add(matchingCommissionCost.subtract(basicMatchingCommissionCost));
                                }
                            // 基本報酬－追加報酬が10万円以下の場合
                            } else {
                                if (useFreeCount > 0) {
                                    // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                    // システム手数料無料人数を-1
                                    useFreeCount--;
                                } else {
                                    // 10万円以下の場合は、システム手数料1万円
                                    BigDecimal matchingCommissionCost = new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1());
                                    // システム手数料1万円を加算
                                    totalMatchingCommissionCost = totalMatchingCommissionCost.add(matchingCommissionCost);
                                    // 報酬増額後の追加システム手数料を算出して加算（報酬増額後のシステム手数料－基本報酬のシステム手数料）
                                    overMatchingCommissionCost = overMatchingCommissionCost.add(matchingCommissionCost.subtract(basicMatchingCommissionCost));
                                }
                            }
                        }
                    // 追加報酬がない場合
                    } else {
                        // 基本報酬が10万円を超える場合
                        if (new BigDecimal(job.getAppearanceFee()).intValue() > Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())) {
                            if (useFreeCount > 0) {
                                // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                // システム手数料無料人数を-1
                                useFreeCount--;
                            } else {
                                // 基本報酬のシステム手数料を加算
                                totalMatchingCommissionCost = totalMatchingCommissionCost.add(basicMatchingCommissionCost);
                            }
                        } else {
                            if (useFreeCount > 0) {
                                // システム手数料無料人数が0より多い場合は、システム手数料関連の計算はなし。
                                // システム手数料無料人数を-1
                                useFreeCount--;
                            } else {
                                // 基本報酬のシステム手数料を加算
                                totalMatchingCommissionCost = totalMatchingCommissionCost.add(basicMatchingCommissionCost);
                            }
                        }
                    }
                }

                // 消費税額合計を計算（(基本報酬合計 + 追加報酬合計 + システム手数料合計) * 税率）
                consumptionTaxCost = (subTotal.add(addFeeTotal).add(totalMatchingCommissionCost))
                        .multiply(new BigDecimal(this.settlementConfig.getConsumptionTax())).setScale(pointPosition, point);
                // 総請求額を計算（基本報酬合計 + 追加報酬合計 + システム手数料合計 + 消費税額合計）
                invoiceAmount = subTotal.add(addFeeTotal).add(totalMatchingCommissionCost).add(consumptionTaxCost);
                // ソニペ手数料合計を計算
                sonyPaymentCost = invoiceAmount.multiply(new BigDecimal(this.settlementConfig.getTaxSonyPayment())).setScale(pointPosition, point).intValue();

                // SettlementOrderDtoにセット
                settlement.setSubtotal(subTotal.intValue());
                settlement.setAddFeeTotal(addFeeTotal.longValue());
                settlement.setConsumptionTaxCost(consumptionTaxCost.intValue());
                settlement.setInvoiceAmount(invoiceAmount.intValue());
                settlement.setOverMatchingCommissionCost(overMatchingCommissionCost.intValue());
                settlement.setCount(count);
                settlement.setMatchingCommissionFreeCount(matchingCommissionFreeCount);
                settlement.setSonyPaymentCost(sonyPaymentCost);
                return settlement;
            }

            private SettlementOrderDto execute(Offer offer){
                OfferTalent offerTalent = offer.getOfferTalent() ;
                SettlementOrderDto settlement = null;
                if(offerTalent != null){
                    settlement = calculateTalent(offerTalent.getTalentAppearanceFee());
                    settlement.setInvoiceAmount(settlement.getSubtotal());
                }else if(offer.getOfferModel() != null){
                    OfferModel offerModel = offer.getOfferModel();
                    settlement = calculateTalent(offerModel.getAppearanceFee());
                    settlement.setInvoiceAmount(settlement.getSubtotal());
                }else{
                    settlement = calculateTalent(offer.getJob().getAppearanceFee());
                    settlement.setInvoiceAmount(settlement.getSubtotal());
                }
                settlement.setCount(1);
                return settlement;
            }

            /**
             * 追加決済の金額計算
             *
             * @param job 決済する案件情報
             * @param addFee 追加決済金額
             */
            private SettlementOrderDto updateExecute(
                    Job job, //job
                    Integer addFee, //今回の追加決済金額
                    byte increaseType,
                    List<IncreaseRemuneration> remunerationList, //この案件のこのキャストに対する過去の追加決済
                    Offer offer, //offer（募集はnull）
                    Subscriber subscriber, //subscriber（指名はnull）
                    List<CalcAddFeeDto> calcDto, //このキャスト以外のキャスト報酬リスト（増額含む）
                    long usedFreeCount){ //案件決済に適用したシステム手数料無料人数

                // 決済人数（追加決済はひとりずつ決済するため１固定）
                int count = 1;

                //小数点以下の丸め込みは「切り捨て」
                int point = BigDecimal.ROUND_DOWN;
                int pointPosition = 0;

                // 今回追加決済分のsettlementOrderDtoを作成

                SettlementOrderDto settlement = new SettlementOrderDto();

                //システム手数料の計算のための準備
                // 決済対象キャストの候補者ID
                long subscriberId = 0L;
                //過去の追加決済金額を合算
                BigDecimal settlementAddFee = BigDecimal.ZERO;
                // Sum actual fee
                List<BigDecimal> increaseActualFees = new ArrayList<>();
                //決済前報酬増額がされていれば加算
                if(subscriber != null){
                	subscriberId = subscriber.getId();
                    if(subscriber.getAddFee() != null){
                        if(subscriber.isIncreaseFlag()){
                            settlementAddFee = settlementAddFee.add(BigDecimal.valueOf(subscriber.getAddFee()));
                        }else{
                            settlementAddFee = settlementAddFee.subtract(BigDecimal.valueOf(subscriber.getAddFee()));
                        }
                    }
                }else{
                    if(offer.getAddFee() != null){
                    	subscriberId = offer.getId();
                        if(offer.isIncreaseFlag()){
                            settlementAddFee = settlementAddFee.add(BigDecimal.valueOf(offer.getAddFee()));
                        }else{
                            settlementAddFee = settlementAddFee.subtract(BigDecimal.valueOf(offer.getAddFee()));
                        }
                    }
                }
                //今までに行った追加決済の金額を加算 (追加決済IDがnullでない、を条件にしているので、事実上決済後増額分のみ取得できている状態。)
                for (IncreaseRemuneration remuneration : remunerationList) {
                    if (remuneration.getIncreaseType() == IncreaseRemunerationType.INCREASE_FEE.getTypeNumber()) {
                        if (remuneration.isIncreaseFlag()) {
                            settlementAddFee = settlementAddFee.add(BigDecimal.valueOf(remuneration.getAddFee()));
                        } else {
                            settlementAddFee = settlementAddFee.subtract(BigDecimal.valueOf(remuneration.getAddFee()));
                        }
                    } else if (remuneration.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber()) {
                        increaseActualFees.add(BigDecimal.valueOf(remuneration.getAddFee()));
                    }
                }

                // 基本報酬＋追加決済総額
                BigDecimal totalRemunerationBefore = BigDecimal.ZERO;
                BigDecimal jobAppearanceFee = BigDecimal.valueOf(job.getAppearanceFee());
                totalRemunerationBefore = totalRemunerationBefore.add(jobAppearanceFee);
                totalRemunerationBefore = totalRemunerationBefore.add(settlementAddFee);
                // 基本報酬＋追加決済総額＋今回の追加決済金額
                BigDecimal totalRemunerationAfter = totalRemunerationBefore;

                boolean isEP = job.getClient().getUser().getTypeId() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
                        || job.getClient().getUser().getTypeId() == Constants.Common.AccountType.AGENCY_ACCOUNT_ID;
                if (increaseType != IncreaseRemunerationType.ACTUAL_COST.getTypeNumber()) {
                    if (!increaseActualFees.isEmpty()) {
                        settlement = calculateForIncreaseRemuneration(addFee, jobAppearanceFee, settlementAddFee, increaseActualFees);
                    } else {
                        if (isEP) {
                            settlement = calculateModelEnterprise(addFee, count, 0);
                        } else {
                                // システム手数料無料を考慮しない一人あたりの金額を計算
                            settlement = calculateModel(addFee, count, 0);
                        }
                    }
                } else {
                    settlement = calculateModelActualFee(addFee, jobAppearanceFee, settlementAddFee, increaseActualFees);
                }
                //追加決済のため、基本のシステム手数料は発生しないため無料フラグを立てる(追加手数料はOverMatchingCommissionCostに格納)
                settlement.setMatchingCommissionFreeCount(1);
                settlement.setIncreaseType(increaseType);
                totalRemunerationAfter = totalRemunerationAfter.add(BigDecimal.valueOf(settlement.getRemuneration()));

                // 「システム手数料無料」の対象とするかの判定
                boolean isFreeMCCost = false;

                // 案件の決済時に「システム手数料無料人数」が1人以上いた場合
                if (usedFreeCount > 0) {
                    // 今回の追加報酬も含めたキャスト金額をcalcDtoに追加
                    long calcFee = totalRemunerationAfter.longValue();
                    calcDto.add(new CalcAddFeeDto(
                            calcFee,
                            subscriberId
                    ));
                    // システム手数料無料は報酬価格の低いキャストから適用するため、calcDtoを報酬価格の昇順でソートする
                    calcDto.sort((a, b) -> (a.getAddFee().intValue()) - (b.getAddFee().intValue()));

                    //今回決済対象のキャストの報酬総額が、キャスト報酬の低い順から数えて、システム手数料無料人数の範囲内であれば、追加システム手数料も無料とする
                    // 案件のシステム手数料無料人数分だけ繰り返し処理
                    for (int i = 0; i < (int)usedFreeCount; i ++) {
                    	CalcAddFeeDto dto = calcDto.get(i);
                    	if (dto.getSubscriberId() == subscriberId) {
                    		isFreeMCCost = true;
                    	}
                    }
                }

                // プロダクションとエージェントの場合
                if (job.getClient().getUser().getTypeId() == Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID
                        || job.getClient().getUser().getTypeId() == Constants.Common.AccountType.AGENCY_ACCOUNT_ID) {
                    isFreeMCCost =true;
                }

                if (isFreeMCCost) {
                    // システム手数料無料の場合
                    settlement.setOverMatchingCommissionCost(0);
                } else {
                    if (increaseType != IncreaseRemunerationType.ACTUAL_COST.getTypeNumber() && increaseActualFees.isEmpty()) {
                        // 追加システム手数料を計算
                        settlement.setOverMatchingCommissionCost(calculateModel(totalRemunerationAfter.intValue(), count, 0).getMatchingCommissionCost() - calculateModel(totalRemunerationBefore.intValue(), count, 0).getMatchingCommissionCost());
                    }
                }

                settlement.setCount(count);

                // 今回の決済金額（追加報酬金額＋追加システム手数料）
                BigDecimal subTotal = BigDecimal.ZERO;
                subTotal = subTotal.add(BigDecimal.valueOf(settlement.getRemuneration()));
                subTotal = subTotal.add(BigDecimal.valueOf(settlement.getOverMatchingCommissionCost()));
                settlement.setSubtotal(subTotal.intValue());

                // 今回の決済金額（追加報酬金額＋追加システム手数料）から、消費税額を算出
                BigDecimal consumptionTaxCost = BigDecimal.ZERO;
                consumptionTaxCost = subTotal.multiply(new BigDecimal(this.settlementConfig.getConsumptionTax())).setScale(pointPosition, point);
                settlement.setConsumptionTaxCost(consumptionTaxCost.intValue());

                //税込の決済総額を算出
                BigDecimal invoiceAmount = BigDecimal.ZERO;
                invoiceAmount = invoiceAmount.add(subTotal);
                invoiceAmount = increaseType == IncreaseRemunerationType.INCREASE_FEE.getTypeNumber() ? invoiceAmount.add(consumptionTaxCost) : invoiceAmount;
                settlement.setInvoiceAmount(invoiceAmount.intValue());

                return settlement;
            }

             /**
             * モデル用計算(一人当たり決済計算)
             * @param appearanceFee ギャラ金額
             */
            private SettlementOrderDto calculateModel(int appearanceFee, int count, int useFreeCount) {

                // 消費税
                BigDecimal consumptionTaxCost = BigDecimal.ZERO;

                // マッチング手数料
                BigDecimal matchingCommissionCost = BigDecimal.ZERO;

                // ソニペ手数料
                BigDecimal sonyPaymentCost = BigDecimal.ZERO;

                // 小計
                BigDecimal subTotal = BigDecimal.ZERO;

                // 小数点設定
                //TODO: 小数点以下切り捨て
                int point = BigDecimal.ROUND_DOWN;
                int pointPosition = 0;


                //TODO:源泉徴収料計算（未使用）
//                // 源泉徴収１
//                BigDecimal taxWithHolding1 = BigDecimal.ZERO;
//                // 源泉徴収2
//                BigDecimal taxWithHolding2 = BigDecimal.ZERO;
//
//                int highFee = this.settlementConfig.getStartTaxWithHolding2();
//                // 源泉徴収1 + 源泉徴収2
//                BigDecimal taxWithHoldingCost = BigDecimal.ZERO;
//                if(appearanceFee >= highFee){
//                    taxWithHolding1 = new BigDecimal(highFee);
//                    // ギャラ - 100万 * ( 1 + 源泉徴収(high) )
//                    // 源泉徴収2
//                    taxWithHolding2 = taxWithHolding2.
//                            add(
//                                    new BigDecimal(appearanceFee)
//                            ).subtract(
//                                    new BigDecimal(highFee)
//                            ).multiply(
//                                    new BigDecimal(this.settlementConfig.getTaxWithHolding2())
//                            );
//                }else{
//                    taxWithHolding1 = new BigDecimal(appearanceFee);
//                }
//
//                // ((ギャラ or 100万) * 源泉徴収(low))
//                // 源泉徴収１
//                taxWithHolding1 = taxWithHolding1
//                    .multiply(
//                        new BigDecimal(this.settlementConfig.getTaxWithHolding1())
//                    );
//
//                // 源泉徴収１ + 源泉徴収２
//                taxWithHoldingCost = taxWithHolding1.add(taxWithHolding2);
//

                // マッチング手数料算出6/5リリース以前
//                if(
//                        (
//                            this.settlementConfig.getMatchingCommissionJobStart1() == null ||
//                            count >= Integer.parseInt(this.settlementConfig.getMatchingCommissionJobStart1())
//                        ) &&
//                        count < Integer.parseInt(this.settlementConfig.getMatchingCommissionJobStart2())){
//                    matchingCommissionCost = matchingCommissionCost.add(
//                            new BigDecimal(this.settlementConfig.getMatchingCommissionJob1())
//                    ).setScale(pointPosition, point);
//                }else if(
//                        count >= Integer.parseInt(this.settlementConfig.getMatchingCommissionJobStart2()) &&
//                        count < Integer.parseInt(this.settlementConfig.getMatchingCommissionJobStart3())
//                      ){
//                    matchingCommissionCost = matchingCommissionCost.add(
//                            new BigDecimal(
//                            		this.settlementConfig.getMatchingCommissionJob1()
//                            ).multiply(
//                                    BigDecimal.ONE.subtract(
//                                        new BigDecimal(
//                                                this.settlementConfig.getMatchingCommissionJob2()
//                                        )
//                                    )
//                            )
//                    ).setScale(pointPosition, point);
//                }else if(count >= Integer.parseInt(this.settlementConfig.getMatchingCommissionJobStart3())){
//                    matchingCommissionCost = matchingCommissionCost.add(
//                            new BigDecimal(
//                            		this.settlementConfig.getMatchingCommissionJob1()
//                            ).multiply(
//                                    BigDecimal.ONE.subtract(
//                                        new BigDecimal(
//                                                this.settlementConfig.getMatchingCommissionJob3()
//                                        )
//                                    )
//                            )
//                    ).setScale(pointPosition, point);
//                }

                // マッチング手数料算出(ギャラ * マッチング率)6/5リリース以降
                if(
                        (
                                this.settlementConfig.getMatchingCommissionJobStart1() == null ||
                                        appearanceFee >= Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart1())
                        ) &&
                                appearanceFee < Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())
                        ){
                    matchingCommissionCost = matchingCommissionCost.add(
                            new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1())
                    ).setScale(pointPosition, point);
                }else if(appearanceFee >= Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())){
                    matchingCommissionCost = matchingCommissionCost.add(
                            new BigDecimal(appearanceFee).multiply(
                                    new BigDecimal(
                                            this.settlementConfig.getMatchingCommissionOffer2()
                                    )
                            )
                    ).setScale(pointPosition, point);
                }

                // ギャラ + マッチング手数料
                subTotal = subTotal.add(
                                matchingCommissionCost
                           ).add(
                                new BigDecimal(appearanceFee)
                           );

                // 消費税(小計 + 消費税率)
                consumptionTaxCost = subTotal.multiply( new BigDecimal(this.settlementConfig.getConsumptionTax())).setScale(pointPosition, point);

                subTotal = subTotal.add( consumptionTaxCost );

                //  ソニペ手数料算出(合計 * ソニペ手数率)
                sonyPaymentCost = subTotal
                        .multiply(
                                new BigDecimal(this.settlementConfig.getTaxSonyPayment())
                        ).setScale(pointPosition, point);


                SettlementOrderDto result = new SettlementOrderDto();

                result.setSubtotal(subTotal.intValue());
                result.setRemuneration(appearanceFee);
                result.setMatchingCommissionCost(matchingCommissionCost.intValue());
                result.setConsumptionTaxCost(consumptionTaxCost.intValue());
                result.setSonyPaymentCost(sonyPaymentCost.intValue());
                result.setConsumptionTax(this.settlementConfig.getConsumptionTax());
                return result;
            }

            /**
             * タレント用計算(一人当たり決済計算)
             * @param appearanceFee ギャラ金額
             */
            private SettlementOrderDto calculateTalent(int appearanceFee) {
                // 消費税
                BigDecimal consumptionTaxCost = BigDecimal.ZERO;

                // マッチング手数料
                BigDecimal matchingCommissionCost = BigDecimal.ZERO;

                // ソニペ手数料
                BigDecimal sonyPaymentCost = BigDecimal.ZERO;

                // 小計
                BigDecimal subTotal = BigDecimal.ZERO;

                // 小数点設定
                //TODO: 小数点以下切り捨て
                int point = BigDecimal.ROUND_DOWN;
                int pointPosition = 0;

                // マッチング手数料算出(ギャラ * マッチング率)
                if(
                        (
                            this.settlementConfig.getMatchingCommissionJobStart1() == null ||
                            appearanceFee >= Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart1())
                         ) &&
                         appearanceFee < Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())
                ){
                    matchingCommissionCost = matchingCommissionCost.add(
                            new BigDecimal(this.settlementConfig.getMatchingCommissionOffer1())
                    ).setScale(pointPosition, point);
                }else if(appearanceFee >= Integer.parseInt(this.settlementConfig.getMatchingCommissionOfferStart2())){
                    matchingCommissionCost = matchingCommissionCost.add(
                            new BigDecimal(appearanceFee).multiply(
                                    new BigDecimal(
                                            this.settlementConfig.getMatchingCommissionOffer2()
                                    )
                            )
                    ).setScale(pointPosition, point);
                }

                // ギャラ + マッチング手数料
                subTotal = subTotal.add(matchingCommissionCost).add(new BigDecimal(appearanceFee));

                // 消費税(小計 + 消費税率)
                consumptionTaxCost = subTotal.multiply( new BigDecimal(this.settlementConfig.getConsumptionTax())).setScale(pointPosition, point);

                subTotal = subTotal.add( consumptionTaxCost );

                //  ソニペ手数料算出(合計 * ソニペ手数率)
                sonyPaymentCost = subTotal.multiply( new BigDecimal(this.settlementConfig.getTaxSonyPayment())).setScale(pointPosition, point);

                SettlementOrderDto result = new SettlementOrderDto();
                result.setSubtotal(subTotal.intValue());
                result.setMatchingCommissionCost(matchingCommissionCost.intValue());
                result.setRemuneration(appearanceFee);
                result.setSonyPaymentCost(sonyPaymentCost.intValue());
                result.setConsumptionTaxCost(consumptionTaxCost.intValue());
                result.setConsumptionTax(this.settlementConfig.getConsumptionTax());
                return result;
            }

            /**
             * モデル用計算(一人当たり決済計算) Enterprise用
             * @param appearanceFee ギャラ金額
             */
            private SettlementOrderDto calculateModelEnterprise(int appearanceFee, int count, int useFreeCount) {

                // 消費税
                BigDecimal consumptionTaxCost = BigDecimal.ZERO;

                // マッチング手数料
                BigDecimal matchingCommissionCost = BigDecimal.ZERO;

                // ソニペ手数料
                BigDecimal sonyPaymentCost = BigDecimal.ZERO;

                // 小計
                BigDecimal subTotal = BigDecimal.ZERO;

                // 小数点設定
                //TODO: 小数点以下切り捨て
                int point = BigDecimal.ROUND_DOWN;
                int pointPosition = 0;

                // ギャラ + マッチング手数料
                subTotal = subTotal.add(
                                matchingCommissionCost
                           ).add(
                                new BigDecimal(appearanceFee)
                           );

                // 消費税(小計 + 消費税率)
                consumptionTaxCost = subTotal.multiply( new BigDecimal(this.settlementConfig.getConsumptionTax())).setScale(pointPosition, point);

                subTotal = subTotal.add( consumptionTaxCost );

                //  ソニペ手数料算出(合計 * ソニペ手数率)
                sonyPaymentCost = subTotal
                        .multiply(
                                new BigDecimal(this.settlementConfig.getTaxSonyPayment())
                        ).setScale(pointPosition, point);

                SettlementOrderDto result = new SettlementOrderDto();

                result.setSubtotal(subTotal.intValue());
                result.setRemuneration(appearanceFee);
                result.setMatchingCommissionCost(matchingCommissionCost.intValue());
                result.setConsumptionTaxCost(consumptionTaxCost.intValue());
                result.setSonyPaymentCost(sonyPaymentCost.intValue());
                result.setConsumptionTax(this.settlementConfig.getConsumptionTax());
                return result;
            }

            private SettlementOrderDto calculateModelActualFee(int actualFee, BigDecimal jobAppearanceFee, BigDecimal settlementAddFee, List<BigDecimal> increaseActualFees) {

                BigDecimal bigActualFee = new BigDecimal(actualFee);
                BigDecimal systemUsageFeeTaxActual;

                BigDecimal sumSystemFeeBefore = BigDecimal.ZERO;
                BigDecimal sumActualFeeBefore = BigDecimal.ZERO;
                for (BigDecimal increaseActualFee: increaseActualFees) {
                    BigDecimal systemUsageFeeTaxActualBefore = calculateActualSystemFeeWithTax(increaseActualFee, jobAppearanceFee, settlementAddFee, sumActualFeeBefore, sumSystemFeeBefore);
                    sumActualFeeBefore = sumActualFeeBefore.add(increaseActualFee);
                    sumSystemFeeBefore = sumSystemFeeBefore.add(systemUsageFeeTaxActualBefore);
                }

                systemUsageFeeTaxActual = calculateActualSystemFeeWithTax(BigDecimal.valueOf(actualFee), jobAppearanceFee, settlementAddFee, sumActualFeeBefore, sumSystemFeeBefore);

                BigDecimal subTotal = bigActualFee.add(systemUsageFeeTaxActual);

                SettlementOrderDto result = new SettlementOrderDto();

                result.setSubtotal(subTotal.intValue());
                result.setRemuneration(actualFee);
                result.setMatchingCommissionCost(0);
                result.setConsumptionTaxCost(0);
                result.setOverMatchingCommissionCost(systemUsageFeeTaxActual.intValue());
                result.setSonyPaymentCost(0);
                result.setConsumptionTax(this.settlementConfig.getConsumptionTax());
                return result;
            }

            private BigDecimal calculateActualSystemFeeWithTax(BigDecimal bigActualFee, BigDecimal jobAppearanceFee, BigDecimal settlementAddFee, BigDecimal sumActualFeeBefore, BigDecimal sumSystemFeeBefore) {
                int point = BigDecimal.ROUND_DOWN;
                int pointPosition = 0;
                BigDecimal taxMultiple = new BigDecimal("1.1");
                BigDecimal taxPercent = new BigDecimal("0.1");
                BigDecimal peakForServiceFee = new BigDecimal("10000");
                BigDecimal sumPeakForServiceFee = new BigDecimal("110000");
                BigDecimal jobTax = jobAppearanceFee.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal systemUsageFeeWithJob = jobAppearanceFee.multiply(taxPercent).setScale(pointPosition, point);
                systemUsageFeeWithJob = systemUsageFeeWithJob.intValue() <= peakForServiceFee.intValue() ? peakForServiceFee : systemUsageFeeWithJob;
                BigDecimal jobSystemFeeWithTax = systemUsageFeeWithJob.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal addFeeWithTax = settlementAddFee.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal systemUsageFeeWithAddFee = ((jobAppearanceFee.add(addFeeWithTax)).multiply(taxPercent).setScale(pointPosition, point)).subtract(jobSystemFeeWithTax);
                systemUsageFeeWithAddFee = (addFeeWithTax.add(systemUsageFeeWithJob)).intValue() <= sumPeakForServiceFee.intValue() ? BigDecimal.ZERO : systemUsageFeeWithAddFee;
                BigDecimal systemUsageFeeWithAddFeeTax = systemUsageFeeWithAddFee.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal systemUsageFeeTaxActual;
                BigDecimal sumFee = (jobTax.add(addFeeWithTax).add(bigActualFee).add(sumActualFeeBefore));
                if (jobTax.add(addFeeWithTax).add(sumActualFeeBefore).intValue() > sumPeakForServiceFee.intValue()) {
                    systemUsageFeeTaxActual = bigActualFee.multiply(taxPercent).setScale(pointPosition, point);
                } else if (sumFee.intValue() <= sumPeakForServiceFee.intValue()) {
                    systemUsageFeeTaxActual = BigDecimal.ZERO;
                } else {
                    systemUsageFeeTaxActual = (sumFee).multiply(taxPercent).subtract(jobSystemFeeWithTax).subtract(systemUsageFeeWithAddFeeTax).subtract(sumSystemFeeBefore).setScale(pointPosition, point);
                }

                return systemUsageFeeTaxActual;
            }

            private SettlementOrderDto calculateForIncreaseRemuneration(int increaseRemuneration, BigDecimal jobAppearanceFee, BigDecimal settlementAddFee, List<BigDecimal> increaseActualFees) {
                int point = BigDecimal.ROUND_DOWN;
                int pointPosition = 0;
                BigDecimal sumSystemFeeBefore = BigDecimal.ZERO;
                BigDecimal sumActualFeeBefore = BigDecimal.ZERO;
                BigDecimal taxPercent = new BigDecimal("0.1");

                BigDecimal increaseFee = new BigDecimal(increaseRemuneration);
                BigDecimal systemFee;
                for (BigDecimal increaseActualFee: increaseActualFees) {
                    BigDecimal systemUsageFeeTaxActualBefore = calculateActualSystemFeeWithTax(increaseActualFee, jobAppearanceFee, settlementAddFee, sumActualFeeBefore, sumSystemFeeBefore);
                    sumActualFeeBefore = sumActualFeeBefore.add(increaseActualFee);
                    sumSystemFeeBefore = sumSystemFeeBefore.add(systemUsageFeeTaxActualBefore);
                }

                systemFee = calculateIncreaseRemunerationSystemFee(BigDecimal.valueOf(increaseRemuneration), jobAppearanceFee, settlementAddFee, sumActualFeeBefore, sumSystemFeeBefore);

                BigDecimal subTotal = increaseFee.add(systemFee);

                SettlementOrderDto result = new SettlementOrderDto();
                
                result.setSubtotal(subTotal.intValue());
                result.setRemuneration(increaseRemuneration);
                result.setMatchingCommissionCost(0);
                result.setConsumptionTaxCost(subTotal.multiply(taxPercent).setScale(pointPosition, point).intValue());
                result.setOverMatchingCommissionCost(systemFee.intValue());
                result.setSonyPaymentCost(0);
                result.setConsumptionTax(this.settlementConfig.getConsumptionTax());
                return result;
            }

            private BigDecimal calculateIncreaseRemunerationSystemFee(BigDecimal increaseRemuneration, BigDecimal jobAppearanceFee, BigDecimal settlementAddFee, BigDecimal sumActualFeeBefore, BigDecimal sumSystemFeeBefore) {
                int point = BigDecimal.ROUND_DOWN;
                int pointPosition = 0;
                BigDecimal taxMultiple = new BigDecimal("1.1");
                BigDecimal taxPercent = new BigDecimal("0.1");
                BigDecimal peakForServiceFee = new BigDecimal("10000");
                BigDecimal sumPeakForServiceFee = new BigDecimal("110000");
                BigDecimal sumIncreaseFeeWithTax = increaseRemuneration.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal jobTax = jobAppearanceFee.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal systemUsageFeeWithJob = jobAppearanceFee.multiply(taxPercent).setScale(pointPosition, point);
                systemUsageFeeWithJob = systemUsageFeeWithJob.intValue() <= peakForServiceFee.intValue() ? peakForServiceFee : systemUsageFeeWithJob;
                BigDecimal jobSystemFeeWithTax = systemUsageFeeWithJob.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal addFeeWithTax = settlementAddFee.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal systemUsageFeeWithAddFee = ((jobAppearanceFee.add(settlementAddFee)).multiply(taxPercent).setScale(pointPosition, point)).subtract(systemUsageFeeWithJob);
                systemUsageFeeWithAddFee = (addFeeWithTax.add(jobTax)).intValue() <= sumPeakForServiceFee.intValue() ? BigDecimal.ZERO : systemUsageFeeWithAddFee;
                BigDecimal systemUsageFeeWithAddFeeTax = systemUsageFeeWithAddFee.multiply(taxMultiple).setScale(pointPosition, point);
                BigDecimal systemUsageFeeTaxActual;
                BigDecimal sumFee = (jobTax.add(addFeeWithTax).add(sumIncreaseFeeWithTax).add(sumActualFeeBefore));
                if (sumFee.intValue() <= sumPeakForServiceFee.intValue()) {
                    systemUsageFeeTaxActual = BigDecimal.ZERO;
                } else {
                    systemUsageFeeTaxActual = (sumFee).multiply(taxPercent).subtract(jobSystemFeeWithTax).subtract(systemUsageFeeWithAddFeeTax).subtract(sumSystemFeeBefore).setScale(pointPosition, point);
                }

                return systemUsageFeeTaxActual.divide(taxMultiple, point).setScale(pointPosition, point);
            }
        }

    }

}
