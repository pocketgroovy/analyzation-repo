package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.csv.SettlementOrderCsvDto;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

/**
 * Created by m-fujii on 2017/10/02.
 */
public interface SettlementOrderCsvDtoRepository {
    List<SettlementOrderCsvDto> getSettlementOrderCsvListAddCast(Byte periodColumn, int periodStartDate, int periodEndDate, int limit, int offset);

    Integer getSizeSettlementOrderCsvListAddCast(Byte periodColumn, int periodStartDate, int periodEndDate);

    List<SettlementOrderCsvDto> getSettlementOrderCsvMfList(Byte periodColumn, int periodStartDate, int periodEndDate);

    //admin画面アライアンスCSV出力
    List<SettlementOrderCsvDto> getSettlementOrderCsvAlliance(int alliance_id);

}
