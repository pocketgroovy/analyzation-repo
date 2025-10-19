package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ClientCsv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * client テーブルリポジトリ
 */
public interface ClientCsvRepository extends JpaRepository<ClientCsv, Long>, JpaSpecificationExecutor<ClientCsv> {

	@Query(value="SELECT c.*, u.alliance_indification_code, al.name as alliance_name, al.subdomain as alliance_subdomain, u.name name, u.kana kana, u.email email, u.last_login last_login, u.created created, a.code code, "
			+ "cc.recruitment_count recruitment_count, cc.designation_count designation_count, cc.recruitment_establishment_count recruitment_establishment_count, cc.designation_establishment_count designation_establishment_count, cs.payment_type as client_payment_type, c.emergency_contact "
			+ "FROM client c "
			+ "inner join user u on c.user_id = u.id "
			+ "left join alliance al ON u.alliance_id = al.id "
			+ "left join client_settlement cs ON c.user_id = cs.client_id "
			+ "left join agency a on c.agency_id = a.id "
			+ "left join client_use_count cc on c.user_id = cc.client_id where u.type_id=1 and u.user_status=1", nativeQuery=true)
	List<ClientCsv> activeClientCsvList();

}
