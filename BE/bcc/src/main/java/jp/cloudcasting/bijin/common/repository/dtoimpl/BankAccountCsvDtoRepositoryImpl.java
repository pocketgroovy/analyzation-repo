package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.BankAccountCsvDtoRepository;
import jp.cloudcasting.bijin.portal.dto.csv.BankAccountCsvDto;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BankAccountCsvDtoRepositoryImpl implements BankAccountCsvDtoRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<BankAccountCsvDto> findByListByWorkEndDate(List<Long> castIds) {
        List<BankAccountCsvDto> dtoList = jdbcTemplate.query(
                createSearchSqlByCastId(castIds),
                getSearchParameter(),
                (rs, rowNum1) -> {
                    return new BankAccountCsvDto(
                            rs.getString("u.name"),
                            rs.getString("u.kana"),
                            rs.getString("m.profile_code"),
                            rs.getString("b.bank_name"),
                            rs.getString("b.branch_name"),
                            Crypto.decrypt(rs.getString("b.account_number"),rs.getString("b.encryption_key")),
                            Crypto.decrypt(rs.getString("b.account_holder_name"),rs.getString("b.encryption_key")),
                            Crypto.decrypt(rs.getString("b.account_holder_name_kana"),rs.getString("b.encryption_key")),
                            rs.getString("m.last_name"),
                            rs.getString("m.first_name"),
                            rs.getString("m.last_name_kana"),
                            rs.getString("m.first_name_kana"),
                            Crypto.decrypt(rs.getString("m.zip")),
                            PrefectureHandler.getPrefectureName(rs.getByte("m.current_prefectures_id")),
                            rs.getString("m.address1") != null ? Crypto.decrypt(rs.getString("m.address1")) : "",
                            rs.getString("m.address2") != null ? Crypto.decrypt(rs.getString("m.address2")) : "",
                            rs.getTimestamp("u.created"),
                            rs.getTimestamp("u.last_login"),
                            rs.getString("b.remarks") != null ? Crypto.decrypt(rs.getString("b.remarks"),rs.getString("b.encryption_key")) : "",
                            rs.getLong("m.organizer_id")
                    );
                });
        return dtoList;
    }

    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSql(
            List<String> profileCodeList
    ) {
        String sql="SELECT ";

            sql += " u.name, "
                    + "u.kana, "
                    + " m.profile_code, "
                    + " b.bank_name, "
                    + " b.branch_name, "
                    + " b.account_number, "
                    + " b.account_holder_name, "
                    + " b.account_holder_name_kana, "
                    + "m.last_name, "
                    + "m.first_name, "
                    + "m.last_name_kana, "
                    + "m.first_name_kana, "
                    + "m.zip, "
                    + "m.current_prefectures_id, "
                    + "m.address1, "
                    + "m.address2, "
                    + "u.created, "
                    + "b.encryption_key, "
                    + "u.last_login, "
                    + "b.remarks ,"
                    + "m.organizer_id ";

        //必要なテーブルをjoin
        sql += "FROM model m "
                + " LEFT JOIN user u ON m.user_id = u.id "
                + " LEFT JOIN bank_account b ON m.user_id = b.model_id";

        //WHERE条件作成
        String where = " WHERE ";

        for(int i = 0; i < profileCodeList.size(); i++){
            if(i == ( profileCodeList.size() - 1 )){
                where += "m.profile_code = '" + profileCodeList.get(i).trim() + "';";
            }else{
                where += "m.profile_code = '" + profileCodeList.get(i).trim() + "' OR ";
            }
        }

        sql += where;

        return sql;
    }
    
    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSqlByCastId(
            List<Long> castIds
    ) {
        String sql="SELECT ";

            sql += " u.name, "
                    + "u.kana, "
                    + " m.profile_code, "
                    + " b.bank_name, "
                    + " b.branch_name, "
                    + " b.account_number, "
                    + " b.account_holder_name, "
                    + " b.account_holder_name_kana, "
                    + "m.last_name, "
                    + "m.first_name, "
                    + "m.last_name_kana, "
                    + "m.first_name_kana, "
                    + "m.zip, "
                    + "m.current_prefectures_id, "
                    + "m.address1, "
                    + "m.address2, "
                    + "u.created, "
                    + "b.encryption_key, "
                    + "u.last_login, "
                    + "b.remarks ,"
                    + "m.organizer_id ";

        //必要なテーブルをjoin
        sql += "FROM model m "
                + " LEFT JOIN user u ON m.user_id = u.id "
                + " LEFT JOIN bank_account b ON m.user_id = b.model_id";

        //WHERE条件作成
        String where = " WHERE ";

        for(int i = 0; i < castIds.size(); i++){
            if(i == ( castIds.size() - 1 )){
                where += "m.user_id = '" + castIds.get(i) + "';";
            }else{
                where += "m.user_id = '" + castIds.get(i) + "' OR ";
            }
        }

        sql += where;

        return sql;
    }
    

    /**
     * 条件パラメータ取得
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter(
    ) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }
}
