package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.v2.entity.OrganizerBankAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizerBankAccountRepository extends JpaRepository<OrganizerBankAccountEntity, Long> {}
