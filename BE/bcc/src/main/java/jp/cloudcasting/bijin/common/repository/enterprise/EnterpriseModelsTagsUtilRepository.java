package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import java.util.Map;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseModelTagDto;

/**
 * エンタープライズ用タグ
 */
public interface EnterpriseModelsTagsUtilRepository {
    public List<String> getProfileCodesByTagIds(List<Integer> tagIds);
    public List<EnterpriseModelTagDto> getUserIdsByProfileCodes(String agencyCode, List<String> profileCodes);
    public List<EnterpriseModelTagDto> getUserIdsByAgencyCode(String agencyCode);
}
