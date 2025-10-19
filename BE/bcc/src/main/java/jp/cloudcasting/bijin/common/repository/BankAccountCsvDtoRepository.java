package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.csv.BankAccountCsvDto;

import java.util.List;

/**
 * Created by k-kato on 2017/07/19.
 */
public interface BankAccountCsvDtoRepository {
    List<BankAccountCsvDto> findByListByWorkEndDate(List<Long> castIds);
}
