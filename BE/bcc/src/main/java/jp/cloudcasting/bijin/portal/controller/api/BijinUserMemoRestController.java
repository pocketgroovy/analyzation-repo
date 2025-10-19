package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.entity.UserMemo;
import jp.cloudcasting.bijin.portal.service.UserMemoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("usermemo/api")
@Transactional(readOnly = true)
@Slf4j
public class BijinUserMemoRestController {
    @Autowired
    UserMemoService userMemoService;

    private final int MAX_LENGTH_OF_MEMO = 1000;

    private final String ERROR_MESSAGE_EXCEEDS_1000_CHARACTERS = "memo length exceed max length";

    @Transactional(readOnly = false)
    @PostMapping(value = "save")
    public Map<String, Object> save(@RequestPart("userId") Long userId, @RequestPart(value = "memo") String memo) throws Exception {
        Map<String, Object> result = new HashMap<>();
        UserMemo userMemo = null;
        if (!StringUtils.isBlank(memo)) {
            String memoFinal = memo.replace("\r", "").trim();
            if (memoFinal.length() > MAX_LENGTH_OF_MEMO) {
                throw new Exception(ERROR_MESSAGE_EXCEEDS_1000_CHARACTERS);
            }
            userMemo = userMemoService.saveUserMemo(userId, memoFinal);
        }
        result.put("userMemo", userMemo);
        return result;
    }

    @Transactional(readOnly = false)
    @PostMapping(value = "update")
    public Map<String, Object> update(@RequestPart("userMemoId") Long memoUserId, @RequestPart(value = "memo", required = false) String memo) throws Exception {
        Map<String, Object> result = new HashMap<>();
        String memoFinal = StringUtils.isBlank(memo) ? null : memo.replace("\r", "").trim();
        if (!StringUtils.isBlank(memoFinal) && memoFinal.length() > MAX_LENGTH_OF_MEMO) {
            throw new Exception(ERROR_MESSAGE_EXCEEDS_1000_CHARACTERS);
        }
        userMemoService.updateUserMemo(memoUserId, memoFinal);
        Optional<UserMemo> userMemo = userMemoService.findUserMemoById(memoUserId);
        result.put("userMemo", userMemo);
        return result;
    }

    @GetMapping(value = "memo/userId")
    public Map<String, Object> getMemoByUserId(@RequestParam("userId") Long userId) {
        Map<String, Object> result = new HashMap<>();
        UserMemo userMemo = userMemoService.getMemoByUserId(userId);
        result.put("userMemo", userMemo);
        return result;
    }
}
