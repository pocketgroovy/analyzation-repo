package jp.cloudcasting.bijin.common.repository.calculator.sns;

import jp.cloudcasting.bijin.portal.dto.calculator.sns.SnsInfoCalculator;
import jp.cloudcasting.bijin.portal.dto.calculator.sns.SnsInfoModel;

public interface SnsInfoRepository {

    SnsInfoModel getSnsInfoByProfileCode(String profileCode);

    SnsInfoCalculator getSnsCalculatorSnsByWikiIdAndProfileCode(Long wikiId, String profileCode);

}
