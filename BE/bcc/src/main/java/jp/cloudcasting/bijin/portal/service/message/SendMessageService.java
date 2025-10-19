package jp.cloudcasting.bijin.portal.service.message;

import jp.cloudcasting.bijin.common.entity.MessageLight;
import jp.cloudcasting.bijin.common.repository.MessageLightRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.model.message.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendMessageService {

    private final SubscriberRepository subscriberRepository;

    private final MessageLightRepository messageLightRepository;

    private final OfferRepository offerRepository;

    private final MessageMapper messageMapper;

    public void sendMessageToClientFromAdmin(Long jobId, Long modelId, String urlRedirect, String message, String linkName) {

         Long subscriberId = subscriberRepository.getId(jobId, modelId);

         Long offerId = offerRepository.getId(jobId, modelId);

        MessageLight draftRegistrationMessage =
                messageMapper.createMessageWhenCastRegisteredDraft(message + getStringUrl(urlRedirect, linkName, "black", true), (byte) 1, offerId, subscriberId);
        messageLightRepository.save(draftRegistrationMessage);
    }

    public void sendMessageToClientReadFromAdmin(Long jobId, Long modelId, String message) {

        Long subscriberId = subscriberRepository.getId(jobId, modelId);

        Long offerId = offerRepository.getId(jobId, modelId);

        MessageLight draftRegistrationMessage =
                messageMapper.createMessageWhenCastRegisteredDraft(message, (byte) 2, offerId, subscriberId);
        messageLightRepository.save(draftRegistrationMessage);
    }

    public void sendMessageToCastFromAdmin(Long jobId, Long modelId, String urlRedirect, String message, String linkName) {
        Long subscriberId = subscriberRepository.getId(jobId, modelId);

        Long offerId = offerRepository.getId(jobId, modelId);

        MessageLight draftRegistrationMessage =
                messageMapper.createMessageWhenCastRegisteredDraft(message + getStringUrl(urlRedirect, linkName, "orange", false), (byte) 0, offerId, subscriberId);
        messageLightRepository.save(draftRegistrationMessage);
    }

    private String getStringUrl(String url, String title, String color , boolean isBold){
        if(StringUtils.isBlank(url)){
            return "";
        }
        if(StringUtils.isBlank(title)){
            return "[link]" + url + "[/link]";
        }
        String colorParam = "";
        if(StringUtils.isNoneBlank(color)){
            colorParam = "color = '" + color + "'";
        }

        String titleParam = "title = '" + title + "' ";

        return  "[link " + titleParam + colorParam + " " + (isBold ? "bold = 'true'" : "") + "]" + url + "[/link]";
    }
}
