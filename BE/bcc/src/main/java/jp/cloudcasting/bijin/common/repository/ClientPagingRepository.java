package jp.cloudcasting.bijin.common.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import jp.cloudcasting.bijin.common.entity.Client;

/**
 * Message テーブルリポジトリ
 */
public interface ClientPagingRepository {

	public Page<Client> findClientFromAgency(final long agentId,final String companyName
			,final String kanaCompanyName,final String sortColumn,final String sortOrder
			,final PageRequest pageRequest);
	public Page<Client> findClient(final boolean clientId, final boolean mailAddress, final boolean companyName, final boolean kanaCompanyName,
			final boolean companyAddress, final boolean agentCode, final String searchValue,
			final String sortColumn, final String sortOrder, final PageRequest pageRequest);
	public Page<Client> findOrganizer(final String organizerName,final String organizerCode,
			final String sortColumn,final String order,final PageRequest pageRequest);
}
