package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.v2.entity.BankAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccountEntity, Long> {}
