package jp.cloudcasting.bijin.common.repository.client;

import jp.cloudcasting.bijin.portal.dto.ClientDto;

public interface ClientCustomRepository {

    ClientDto getNameAndEmail(Long jobId);
}
