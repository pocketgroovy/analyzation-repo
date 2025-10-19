package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCopyrightAgreementDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * テーブルリポジトリ
 */
public interface EnterpriseCopyrightAgreementPagingRepository {

    Page<EnterpriseCopyrightAgreementDto> getCopyrightAgreementPage(Pageable pageable, long userId, int sort);

}