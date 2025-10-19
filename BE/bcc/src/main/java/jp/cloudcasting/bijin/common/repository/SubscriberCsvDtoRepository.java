package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.csv.SubscriberCsvDto;

import java.util.List;

public interface SubscriberCsvDtoRepository {
    Integer count(Long jobId);
    List<SubscriberCsvDto> findByList(Long jobId);
}
