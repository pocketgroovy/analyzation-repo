package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.BankAccountLite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Created 2020/07/17.
 * 軽量キャスト口座情報テーブルリポジトリ
 * @deprecated Please use {@link jp.cloudcasting.bijin.v2.repository.BankAccountRepository}
 */
@Deprecated
public interface BankAccountLiteRepository  extends JpaRepository<BankAccountLite, Long>, JpaSpecificationExecutor<BankAccountLite> {
}
