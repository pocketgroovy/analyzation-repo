package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.entity.CandidateDetail;
import jp.cloudcasting.bijin.common.entity.CandidateMemo;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@RestController
@RequestMapping("subscriber/api")
@Secured({Constants.User.Role.MODEL})
@Transactional(readOnly = true)
@Slf4j
public class BijinSubscriberRestController {

    @Autowired
    DatabaseService databaseService;

    /**
     * 案件の応募者リストを取得
     * 
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/job/{jobId}", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public Page<SubscriberLimitDto> getSubscriberPagesOfJob(
            @PathVariable int jobId,
            @RequestParam Optional<String> search,
            @RequestParam Optional<String> sortBy,
            @RequestParam Optional<String> order
        ) {
    		// 指定案件IDを持つsubscriberを取得
    		Page<SubscriberLimitDto> subscribers = databaseService.getSubscribersOfJob(jobId, search.orElse(null), sortBy.orElse(null), order.orElse(null));
    		return subscribers;
    }

    @RequestMapping(value = "/candidate", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Byte changeCandidate(
    		@RequestParam String profileCode,
    		@RequestParam int jobId,
    		@RequestParam byte candidateFlag
    		) {
		
    		// 候補者フラグのトグル
    		byte updatedFlag = databaseService.updateCandidate(jobId, profileCode, candidateFlag);
    		
    		// 変更後のcandidate_flag
    		return updatedFlag;
    }

    @RequestMapping(value = "/memo/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public CandidateMemo getOfferType(@PathVariable long id) {
        CandidateMemo candidateMemo = databaseService.getCandidate(id);
        return candidateMemo;
    }

    @RequestMapping(value = "/memo/register", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public CandidateMemoDto registerCandidateMemo(@RequestPart("memo") @Valid CreateMemoFrom createMemoFrom) {
        createMemoFrom.setRegisterDatetime(new Date());
        createMemoFrom.setUpdateDatetime(new Date());
        CandidateMemoDto dto = databaseService.addCandidateMemo(createMemoFrom);
        return dto;
    }

    @RequestMapping(value = "/memo/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void updateCandidateMemo(
            @PathVariable long id,
            @RequestPart("memo") @Valid CreateMemoFrom createMemoFrom) {
        createMemoFrom.setUpdateDatetime(new Date());
        databaseService.editCandidateMemo(id, createMemoFrom);
    }

    @RequestMapping(value = "/memo/deleteMemo/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public void deleteCandidateMemo(
            @PathVariable long id){
        databaseService.deleteCandidateMemo(id);
    }

    @RequestMapping(value = "/candidateDetail/save", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void registerCandidateDetail(@RequestParam("subscriberId") Long subscriberId,
                                        @RequestParam("offerId") Long offerId,
                                        @RequestParam("externalCheckFlg") byte externalCheckFlg,
                                        @RequestParam("candidateId") Long candidateId) {
        CandidateDetail candidateDetail = new CandidateDetail();
        candidateDetail.setSubscriberId(subscriberId == -1 ? null : subscriberId);
        candidateDetail.setOfferId(offerId == -1 ? null : offerId);
        candidateDetail.setExternalCheckFlg(externalCheckFlg);
        candidateDetail.setRegisterDatetime(new Date());
        candidateDetail.setId(candidateId == -1 ? null : candidateId);
        databaseService.saveCandidateDetail(candidateDetail);
    }


}