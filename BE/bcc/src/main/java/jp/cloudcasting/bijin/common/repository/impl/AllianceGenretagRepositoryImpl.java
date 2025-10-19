package jp.cloudcasting.bijin.common.repository.impl;

import jp.cloudcasting.bijin.common.repository.AllianceGenreTagListRepository;
import jp.cloudcasting.bijin.portal.dto.GenreTagForListDto;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import jp.cloudcasting.bijin.portal.dto.PrivateModelProfileDto;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AllianceGenretagRepositoryImpl implements AllianceGenreTagListRepository {	  

	  @Autowired
	  NamedParameterJdbcTemplate jdbcTemplate;


	  /**
	   * アライアンスログイン後ジャンルタグ取得
	   */
	  @Override
	  public List<GenreTagForListDto> findTagnameById(List<Long> userGenretag) {
		//ベースSQL
	  	String sqlbase ="SELECT g.id,g.name FROM genre_tag g WHERE ";

		  List<GenreTagForListDto> list = jdbcTemplate.query(
				createModelSearchSql(sqlbase,userGenretag),	    		  
				(rs, rowNum) -> {
					return new GenreTagForListDto(
							rs.getLong("g.id"),
							rs.getString("g.name")							
					);
				});

		return list;
	  }

	  /**
	   * アライアンスログイン後ジャンルタグ取得
	   */
	  @Override
	  public List<Long> findUserIdByTagId(List<Long> userGenretag) {
		//ベースSQL
	  	String sqlbase ="SELECT user_id FROM user_genre_tag ug WHERE ug.status = 1 AND ";

		  List<Long> list = jdbcTemplate.query(
			createUserIdSearchSql(sqlbase,userGenretag),	    		  
				(rs, rowNum) -> {
					return rs.getLong("ug.user_id");
				});

		return list;
	  }

	  /**
	   * 条件検索SQL作成
	   * @return SQL
	   */
	  private String createModelSearchSql(String sqlbase,List<Long> genretag) {
	    String sql = sqlbase;

	    if(genretag.size() > 0){
			sql += "( ";
			for(int i = 0;i < genretag.size();i++){
				if(i == 0){
					sql += "g.id = " + genretag.get(i)+ " ";
				}else{
					sql += "OR g.id = " + genretag.get(i)+ " ";
				}
			}
		}
		sql += ") ";

		return sql;
	  }

	  /**
	   * 条件検索SQL作成
	   * @return SQL
	   */
	  private String createUserIdSearchSql(String sqlbase,List<Long> genretag) {
	    String sql = sqlbase;

	    if(genretag.size() > 0){
			sql += "( ";
			for(int i = 0;i < genretag.size();i++){
				if(i == 0){
					sql += "ug.tag_id = " + genretag.get(i)+ " ";
				}else{
					sql += "OR ug.tag_id = " + genretag.get(i)+ " ";
				}
			}
		}
		sql += ") ";

		return sql;
	  }
}
