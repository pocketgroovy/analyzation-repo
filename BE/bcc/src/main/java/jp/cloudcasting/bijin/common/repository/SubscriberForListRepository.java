package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.domain.Page;

import jp.cloudcasting.bijin.portal.dto.SubscriberForListDto;

/**
 * subscriber テーブルリポジトリ
 */
public interface SubscriberForListRepository {

    /**
     * adminからの応募者取得
     *
     * @param subscriberStatus
     * @param messageFlg
     * @param jobName
     * @param castName
     * @param sortColumn
     * @param order
     * @param pageNumber
     * @param pageSize
     * @return
     */
    Page<SubscriberForListDto> findSubscribers(final Integer subscriberStatus, final Byte messageFlg
            , final String jobName, final String castName, final String sortColumn, String order
            , final int pageNumber, final int pageSize);

}