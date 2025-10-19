package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.entity.AutoMessageOffer;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.repository.AutoMessageOfferRepository;
import jp.cloudcasting.bijin.portal.Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

@Service
public class AutoMessageOfferService {
    @Autowired
    AutoMessageOfferRepository autoMessageOfferRepository;

    @Autowired
    DatabaseService databaseService;

    /**
     * Save auto message for offer admin update
     * @param autoMessageOffer
     * @return
     */
    public AutoMessageOffer save(AutoMessageOffer autoMessageOffer) {
        return autoMessageOfferRepository.save(autoMessageOffer);
    }

    /**
     * Find auto message offer
     * @param offerId
     * @param offerStatus
     * @return
     */
    public String findAutoMessageOffer(Long offerId, Byte offerStatus) {
        return autoMessageOfferRepository.findAutoMessageOfferByOfferIdAndOfferStatus(offerId, offerStatus);
    }

    public Byte findReceiverType(Long offerId, Byte offerStatus){
        return autoMessageOfferRepository.findReceiverTypeByOfferIdAndOfferStatus(offerId, offerStatus);
    }

    /**
     * Send auto message offer
     * @param subscriber
     * @param offer
     * @param status
     */
    public void sendAutoMessageOffer(Subscriber subscriber, Offer offer, Byte status) {
        if (Objects.nonNull(subscriber)) {
            String autoMessage = autoMessageOfferRepository.findAutoMessageOfferByOfferIdAndOfferStatus(subscriber.getJob().getId(), status);
            Byte receiverType = autoMessageOfferRepository.findReceiverTypeByOfferIdAndOfferStatus(subscriber.getJob().getId(), status);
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

            if (!StringUtils.isBlank(autoMessage)) {
                Message autoMessageOffer = new Message(
                        subscriber,
                        0,
                        (byte) 0,
                        new Date(),
                        receiverId,
                        receiverType,
                        autoMessage,
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte) 0,
                        null,
                        null
                );
                databaseService.saveMessage(autoMessageOffer);
            }
        } else if (Objects.nonNull(offer)) {
            String autoMessage = autoMessageOfferRepository.findAutoMessageOfferByOfferIdAndOfferStatus(offer.getJob().getId(), status);
            Byte receiverType = autoMessageOfferRepository.findReceiverTypeByOfferIdAndOfferStatus(offer.getJob().getId(), status);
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
            if (!StringUtils.isBlank(autoMessage)) {
                Message autoMessageOffer = new Message(
                        offer,
                        0,
                        (byte) 0,
                        new Date(),
                        receiverId,
                        receiverType,
                        autoMessage,
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte) 0,
                        null,
                        null
                );
                databaseService.saveMessage(autoMessageOffer);
            }
        }
    }
}
