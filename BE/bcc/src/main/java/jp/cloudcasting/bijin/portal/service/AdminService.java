package jp.cloudcasting.bijin.portal.service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jp.cloudcasting.bijin.common.repository.JobSearchPagingRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.dto.JobClientLightDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    SubscriberRepository subscriberRepository;

    @Autowired
    JobSearchPagingRepository jobSearchPagingRepository;

    public Page<JobClientLightDto> getJobsPage(final int pageNumber, final int pageSize, final Byte requestNum,
                                               final String clientName, final String kanaClientName,
                                               final String agentCode, final String jobName, final String jobId,
                                               final String sortColumn, String order) {
        Pageable pageRequest = new PageRequest(pageNumber, pageSize);
        order = order != null ? order : "desc";

        String tmpJobId = null;
        String tmpClientTypeId = null;
        if (jobId != null) {
            tmpJobId = getJobId(jobId);
            tmpClientTypeId = getClientTypeId(jobId);
        }

        Page<JobClientLightDto> page = jobSearchPagingRepository.getAdminJobsLightPage(sortColumn, order, requestNum, pageRequest, clientName, kanaClientName, agentCode, jobName, tmpJobId, tmpClientTypeId);
        return getPaidJobIdByJobClient(page, pageNumber, pageSize);

    }

    private String getJobId(final String target){
        String result = null;
        String regex = "[1-9](.+$)";

        if (getClientTypeId(target) != null){
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(target);
            if (matcher.find()){
                result = matcher.group(0);
            }
        } else{
            if (BigIntObfuscator.listDeobfuscate(target) != null){
                result = BigIntObfuscator.listDeobfuscate(target).toString();
            }
        }

        return result;
    }

    private String getClientTypeId(final String target) {
        String offerClient = "JB00";//一般クライアントの募集案件
        String offerProduction = "PJ00";//プロダクションの募集案件
        String offerAgent = "AJ00";//エージェントの募集案件
        String offerOF00 = "OF00";
        String offerPO00 = "PO00";
        String offerAO00 = "AO00";

        if (target.startsWith(offerClient)) {
            return "1";
        } else if (target.startsWith(offerProduction)) {
            return "3";
        } else if (target.startsWith(offerAgent)) {
            return "8";
        } else if (target.startsWith(offerOF00)) {
            return "1";
        } else if (target.startsWith(offerPO00)) {
            return "3";
        } else if (target.startsWith(offerAO00)) {
            return "8";
        }

        return null;
    }

    private Page<JobClientLightDto> getPaidJobIdByJobClient(Page<JobClientLightDto> page, Integer pageNumber, Integer pageSize) {
        List<Long> pageJobIds = new ArrayList<>();
        List<JobClientLightDto> processedPage = new ArrayList<>();
        Pageable pageable = new PageRequest(pageNumber, pageSize);
        for (JobClientLightDto jobClientDto : page.getContent()) {
            pageJobIds.add(jobClientDto.getJob().getId());
        }
        List<BigInteger> paidJobIds = subscriberRepository.getPaidJobByJobId(pageJobIds);
        for (JobClientLightDto jobClientDto : page.getContent()) {
            if (paidJobIds.contains(BigInteger.valueOf(jobClientDto.getJob().getId()))) {
                jobClientDto.getJob().setAdminJobSettlementStatus(true);
            }
            processedPage.add(jobClientDto);
        }
        return new PageImpl<>(processedPage, pageable, page.getTotalElements());
    }
}
