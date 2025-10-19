package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.client.ClientToDoDto;

public interface ClientToDoRepository {

	/**
	 * clientIDをキーにTODOを取得
	 *
	 * @param id client ID
	 * @return
	 */
	ClientToDoDto findById(long id);
}
