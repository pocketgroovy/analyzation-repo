package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Created by t-iihara on 2017/03/02.
 * @deprecated Please use {@link jp.cloudcasting.bijin.v2.repository.BankAccountRepository}
 */
@Deprecated
public interface BankAccountOldRepository extends JpaRepository<BankAccount, Long>, JpaSpecificationExecutor<BankAccount> {
}
