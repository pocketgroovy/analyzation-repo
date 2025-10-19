package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ModelJobHistoryDto;

import jp.cloudcasting.bijin.portal.dto.model.CastPaymentStatementMonthLightDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * service お仕事履歴ページングリポジトリ
 */
public interface ModelJobHistoryRepository{
    Page<ModelJobHistoryDto> getModelJobHistory(Long userId,String profileCode,byte searchType,String order,String jobType,String searchStatus,Pageable pageable);
    Page<CastPaymentStatementMonthLightDto> getModelPaymentHistory(Long userId, String profileCode, byte searchType, String order, String jobType, String searchStatus, Pageable pageable);
}