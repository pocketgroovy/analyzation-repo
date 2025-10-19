package jp.cloudcasting.bijin.common.repository.impl;

import jp.cloudcasting.bijin.common.entity.Usergenretag;
import jp.cloudcasting.bijin.portal.dto.AllianceModelProfileLightDto;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.repository.AllianceModelSearchRepository;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import jp.cloudcasting.bijin.portal.dto.PrivateModelProfileDto;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Repository
public class AllianceModelSearchRepositoryImpl implements AllianceModelSearchRepository {

	  //ベースSQL（選択句）
	  private static final String SQL_BASE =
	          "SELECT m.user_id,m.profile_code,m.bms_image_hash1,m.catch_copy,u.name FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 AND m.is_open_profile = 1 ";

	  @Autowired
	  NamedParameterJdbcTemplate jdbcTemplate;


	  /**
	   * アライアンスログイン後モデル条件検索ページャ取得
	   */
	  @Override
	  public List<AllianceModelProfileLightDto> findModelByGenretag(List<Usergenretag> userGenretag) {
		List<AllianceModelProfileLightDto> list = jdbcTemplate.query(
				createModelSearchSql(userGenretag),	    		  
				(rs, rowNum) -> {
					return new AllianceModelProfileLightDto(
							rs.getLong("m.user_id"),
							rs.getString("m.profile_code"),
							rs.getString("m.bms_image_hash1"),
							rs.getString("m.catch_copy"),
							rs.getString("u.name")
					);
				});

		return list;
	  }


	  /**
	   * 条件検索SQL作成
	   * @return SQL
	   */
	  private String createModelSearchSql(List<Usergenretag> userGenretag) {
	    String sql = SQL_BASE;

	    if(userGenretag.size() > 0){
			sql += "AND ( ";
			for(int i = 0;i < userGenretag.size();i++){
				if(i == 0){
					sql += "m.user_id = " + userGenretag.get(i).getUserid()+ " ";
				}else{
					sql += "OR m.user_id = " + userGenretag.get(i).getUserid() + " ";
				}
			}
		}
		sql += ") ORDER BY RAND()";
		return sql;
	  }
}
