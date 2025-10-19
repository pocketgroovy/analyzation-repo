package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ClientForEmailEdit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * client テーブルリポジトリ
 */
public interface ClientForEditEmailRepository extends JpaRepository<ClientForEmailEdit, Long>, JpaSpecificationExecutor<ClientForEmailEdit> {
   
    @Query(value = "select u.id as id, u.email as email, u.token, c.icon as icon, c.newsletter_receipt_flg, u.version from client c inner join user u on c.user_id = u.id where u.id = :id and u.user_status = 1", nativeQuery = true)
    ClientForEmailEdit findClient(@Param("id") long id);

}
