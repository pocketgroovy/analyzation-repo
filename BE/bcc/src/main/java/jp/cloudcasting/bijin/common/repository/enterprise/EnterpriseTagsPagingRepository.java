package jp.cloudcasting.bijin.common.repository.enterprise;

import org.springframework.data.domain.Page;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseTagsDto;

/**
 * エンタープライズ用タグページング
 */
public interface EnterpriseTagsPagingRepository {

    /**
     * 指定user_idのタグを取得
     *
     * @param userId
     * @param offset
     * @param size
     * @param query
     * @param order
     * @return
     */
    Page<EnterpriseTagsDto> findTagsByUserId(long userId, int offset, int size, String query, String order);

}
