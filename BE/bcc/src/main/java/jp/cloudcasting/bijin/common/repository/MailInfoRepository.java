package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.MailInfoDto;

import java.util.List;

public interface MailInfoRepository {

    List<MailInfoDto> getMailInfo(
            long jobId, byte subscriberStatus, long jobType);

}
