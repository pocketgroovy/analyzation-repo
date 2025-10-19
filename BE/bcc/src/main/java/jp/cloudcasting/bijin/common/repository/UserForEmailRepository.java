package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.UserForEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UserForEmailRepository extends JpaRepository<UserForEmail, Long>, JpaSpecificationExecutor<UserForEmail> {
    @Query(value = "SELECT u.id, u.name, u.email, u.type_id, u.alliance_id FROM subscriber s JOIN job j ON s.job_id = j.id JOIN user u ON j.client_id = u.id WHERE s.id = :subscriberId", nativeQuery = true)
    UserForEmail findClientBySubscriberId (Long subscriberId);

    @Query(value = "SELECT u.id, u.name, u.email, u.type_id, u.alliance_id FROM subscriber s JOIN model m ON s.profile_code = m.profile_code JOIN user u ON m.user_id = u.id WHERE s.id = :subscriberId", nativeQuery = true)
    UserForEmail findCastBySubscriberId (Long subscriberId);
}
