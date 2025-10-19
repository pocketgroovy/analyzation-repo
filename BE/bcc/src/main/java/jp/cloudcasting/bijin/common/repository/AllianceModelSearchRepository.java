package jp.cloudcasting.bijin.common.repository;
  
import jp.cloudcasting.bijin.common.entity.Usergenretag;
import jp.cloudcasting.bijin.portal.dto.AllianceModelProfileLightDto;
import java.util.List;

/**
 * アライアンス　モデル検索 テーブルリポジトリ
 */
public interface AllianceModelSearchRepository {
	
	List<AllianceModelProfileLightDto> findModelByGenretag(List<Usergenretag> userGenretag);
}