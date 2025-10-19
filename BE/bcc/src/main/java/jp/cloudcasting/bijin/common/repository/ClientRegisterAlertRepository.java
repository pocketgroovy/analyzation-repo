package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ClientRegisterAlertDto;

/**
 * Notify when client registers
 */
public interface ClientRegisterAlertRepository {
    ClientRegisterAlertDto findById(Long id);
}
