package jp.cloudcasting.bijin.common.repository;

import java.math.BigInteger;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jp.cloudcasting.bijin.portal.dto.model.ModelMessageSearchDto;

/**
 * キャストメッセージページングリポジトリ
 * @author maharataisei
 *
 */
public interface ModelMessagesPagingRepository {
	
	Page<ModelMessageSearchDto> selectModelMessageList(
			byte searchType,
			List<BigInteger> messageIdList,
			Pageable pageable);

}
