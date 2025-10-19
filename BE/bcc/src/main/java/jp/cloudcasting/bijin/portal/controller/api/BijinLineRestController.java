package jp.cloudcasting.bijin.portal.controller.api;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.exception.GCSCreditServiceException;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("line/api")
@Transactional(readOnly = true)
@Slf4j
public class BijinLineRestController {

    @Autowired
    LineNotify lineNotify;

    /**
     * Line通知送信
     * @return
     */
    @RequestMapping(method = RequestMethod.POST, value = "/notify")
    @Transactional(readOnly = false)
    public Map<String, Object> call(@RequestParam("access_token") String accessToken) {
        try {
            lineNotify.callEvent(accessToken,"てすと");
            return ImmutableMap.of("result", true);
        } catch (GCSCreditServiceException e) {
            log.info(e.getMessage(), e);
            return ImmutableMap.of("result", false, "message", e.getMessage());
        }
    }

}
