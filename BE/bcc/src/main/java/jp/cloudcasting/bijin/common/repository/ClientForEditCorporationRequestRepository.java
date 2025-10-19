package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ClientForCorporationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * client テーブルリポジトリ
 */
public interface ClientForEditCorporationRequestRepository extends JpaRepository<ClientForCorporationRequest, Long>, JpaSpecificationExecutor<ClientForCorporationRequest> {
   
    @Query(value = "select u.id as id, c.usage_corporate_abbreviation, c.corporate_abbreviation, u.name as name, u.kana as kana, c.staff_division, c.staff_position, c.staff_name, c.staff_name_kana, c.zip as zip, c.address1 as address1 , c.address2 as address2, c.url as url, c.tel as tel, s.payment_type, c.prefecture_id, c.emergency_contact, c.industry_group, c.industry_type, c.material_in_industry from client c inner join user u on c.user_id = u.id inner join client_settlement s on c.user_id = s.client_id where u.id = :id and u.user_status = 1", nativeQuery = true)
    ClientForCorporationRequest findClient(@Param("id") long id);

}
