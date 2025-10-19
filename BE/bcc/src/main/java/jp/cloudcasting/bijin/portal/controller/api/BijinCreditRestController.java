package jp.cloudcasting.bijin.portal.controller.api;

import java.time.LocalDate;
import java.util.Date;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.dto.CreditCardAuthDto;
import jp.cloudcasting.bijin.common.dto.CreditCardCaptureDto;
import jp.cloudcasting.bijin.common.dto.CreditCardCheckDto;
import jp.cloudcasting.bijin.common.dto.CreditCardDeleteDto;
import jp.cloudcasting.bijin.common.exception.GCSCreditServiceException;
import jp.cloudcasting.bijin.common.service.CreditService;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.form.CreditCardForm;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("credit/api")
@Transactional(readOnly = true)
@Slf4j
public class BijinCreditRestController {

    @Autowired
    CreditService creditService;

    /**
     * クレジット番号正当性確認
     * @param form
     * @return
     */
    @RequestMapping(method = RequestMethod.POST, value = "/check")
    public Map<String, Object> check(@RequestBody @Valid CreditCardForm form) {
        try {
            CreditCardCheckDto card = new CreditCardCheckDto(
                    form.getToken()
            );
            creditService.check(card);
            return ImmutableMap.of("result", true);
        } catch (GCSCreditServiceException e) {
            log.info(e.getMessage(), e);
            return ImmutableMap.of("result", false, "message", e.getMessage());
        }
    }
    
}