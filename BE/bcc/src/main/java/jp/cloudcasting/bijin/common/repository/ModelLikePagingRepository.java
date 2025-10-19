package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelLike;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * service お気に入りページングリポジトリ
 */
public interface ModelLikePagingRepository extends PagingRepository<ModelLike> {
    Page<ModelLike> getSortModelLikeByClientId(long clientId, List<String> sort, Sort.Direction direction, Pageable pageable);
}