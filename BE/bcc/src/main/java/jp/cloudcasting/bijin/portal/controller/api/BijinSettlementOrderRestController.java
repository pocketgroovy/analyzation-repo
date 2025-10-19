package jp.cloudcasting.bijin.portal.controller.api;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Objects;

import javax.mail.MessagingException;
import javax.validation.Valid;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.service.message.SendMessageService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;

import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.SettlementOrderDto;
import jp.cloudcasting.bijin.portal.form.CreateSettlementOrderForm;
import jp.cloudcasting.bijin.portal.service.SettlementOrderService;

import static jp.cloudcasting.bijin.portal.ButtonConstants.PAYMENT_COMPLETED_FOR_OFFER_MESSAGE;
import static jp.cloudcasting.bijin.portal.MessageConstants.PAYMENT_SUCCESSFUL_MESSAGE;
import static jp.cloudcasting.bijin.portal.URLConstants.DETAILED_CAST_POST_INFO_URL;

@RestController
@RequestMapping("settlement-order/api")
@Transactional(readOnly = true)
public class BijinSettlementOrderRestController {

    @Autowired
    SettlementOrderService settlementOrderService;

    @Autowired
    SendMessageService sendMessageService;

    @Autowired
    SubscriberRepository subscriberRepository;

    @Autowired
    OfferRepository offerRepository;
    
    /**
     * クレジットカード決済処理
     * @param form
     * @return
     * @throws MessagingException 
     */
    @RequestMapping(method = RequestMethod.POST, value = "/pay")
    @Transactional(readOnly = false)
    public Map.Entry<String, Object> order(@RequestBody @Valid CreateSettlementOrderForm form,
                                           @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        
        SettlementOrderDto result = settlementOrderService.order(form, auth);

        return new AbstractMap.SimpleEntry<>("result", result != null ? result : false);
    }
    
    /**
     * 案件情報決済計算
     * @param id
     * @return
     */
    @RequestMapping(method = RequestMethod.GET, value = "/jobs/{id}/calculate")
    @Transactional
    public SettlementOrderDto calculateJob(@PathVariable Integer id) {
        return settlementOrderService.calculateJob(id);
    }
    
   /**
     * オファー情報決済計算
     * @param id
     * @param messageId
     * @return
     */
    @RequestMapping(method = RequestMethod.GET, value = "/offers/{id}/calculate")
    @Transactional
    public SettlementOrderDto calculateOffer(@PathVariable int id) {
        return settlementOrderService.calculateOffer(id);
    }
    
    /**
     * 案件情報決済計算
     * @param id
     * @param messageId
     * @return
     */
    @RequestMapping(method = RequestMethod.POST, value = "/updatejobs/{id}/calculate/{messageId}")
    @Transactional
    public SettlementOrderDto updateCalculateJob(@PathVariable long id,@PathVariable long messageId) {
        IncreaseRemuneration remuneration = settlementOrderService.getIncreaseRemuneration(messageId);
        SettlementOrderDto dto = settlementOrderService.updateCalculateJob(id, remuneration, messageId);
        dto.setAddFee(remuneration.getAddFee());
        dto.setIncreaseCondition(remuneration.getIncreaseCondition());
        dto.setJobType(0);
        dto.setSubscriberId(id);
        dto.setIncreaseType(remuneration.getIncreaseType());
        return dto;
    }
    
    /**
     * オファー情報決済計算
     * @param id
     * @return
     */
    @RequestMapping(method = RequestMethod.POST, value = "/updateoffers/{id}/calculate/{messageId}")
    @Transactional
    public SettlementOrderDto updateCalculateOffer(@PathVariable long id,@PathVariable long messageId) {
        IncreaseRemuneration remuneration = settlementOrderService.getIncreaseRemuneration(messageId);
        SettlementOrderDto dto = settlementOrderService.updateCalculateOffer(id, remuneration, messageId);
        dto.setAddFee(remuneration.getAddFee());
        dto.setIncreaseCondition(remuneration.getIncreaseCondition());
        dto.setJobType(1);
        dto.setSubscriberId(id);
        dto.setIncreaseType(remuneration.getIncreaseType());
        return dto;
    }

    /**
     * 募集オファー情報決済計算(事務局増額詳細モーダル用)
     * @param id
     * @param remunerationid
     * @return
     */
    @RequestMapping(method = RequestMethod.POST, value = "/updatejobs/{id}/calculate/admin/{remunerationId}")
    @Transactional
    public SettlementOrderDto updateCalculateJobByRemunerationId(@PathVariable long id,@PathVariable long remunerationId) {
        IncreaseRemuneration remuneration = settlementOrderService.getIncreaseRemunerationById(remunerationId);
        //システム利用料無料枠がある場合、決済するタイミングによって、システム利用料が変わることがあるためモーダルを開いた時点での金額計算
        SettlementOrderDto dto = settlementOrderService.updateCalculateJobByRemunerationId(id, remuneration, remunerationId);
        //決済済みであれば、決済後の金額を取得
        if(remuneration.getCompleteSettlementFlag() == 1 && remuneration.getPaymentTiming() == 1 && remuneration.getUpdateOrderId() != null){
            dto = settlementOrderService.getSettlementOrderById(remuneration.getUpdateOrderId());
        }
        dto.setAddFee(remuneration.getAddFee());
        dto.setIncreaseCondition(remuneration.getIncreaseCondition());
        dto.setJobType(0);
        dto.setSubscriberId(id);
        dto.setIncreaseType(remuneration.getIncreaseType());
        return dto;
    }

    /**
     * 指名オファー情報決済計算(事務局増額詳細モーダル用)
     * @param id
     * @param remunerationid
     * @return
     */
    @RequestMapping(method = RequestMethod.POST, value = "/updateoffers/{id}/calculate/admin/{remunerationId}")
    @Transactional
    public SettlementOrderDto updateCalculateOfferByRemunerationId(@PathVariable long id,@PathVariable long remunerationId) {
        IncreaseRemuneration remuneration = settlementOrderService.getIncreaseRemunerationById(remunerationId);
      //システム利用料無料枠がある場合、決済するタイミングによって、システム利用料が変わることがあるためモーダルを開いた時点での金額計算
        SettlementOrderDto dto = settlementOrderService.updateCalculateOfferByRemunerationId(id, remuneration, remunerationId);
      //決済済みであれば、決済後の金額を取得
        if(remuneration.getCompleteSettlementFlag() == 1 && remuneration.getPaymentTiming() == 1 && remuneration.getUpdateOrderId() != null){
            dto = settlementOrderService.getSettlementOrderById(remuneration.getUpdateOrderId());
        }
        dto.setAddFee(remuneration.getAddFee());
        dto.setIncreaseCondition(remuneration.getIncreaseCondition());
        dto.setJobType(1);
        dto.setSubscriberId(id);
        dto.setIncreaseType(remuneration.getIncreaseType());
        return dto;
    }
}