package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.ProductionLogoRepository;
import jp.cloudcasting.bijin.common.repository.UserSearchPagingRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class UserSearchPagingRepositoryImpl implements UserSearchPagingRepository {

	@Autowired
	ModelRepository modelRepository;

	@Autowired
	ProductionLogoRepository productionLogoRepository;

	  //ベースSQL（選択句）
	private static final String SQL_SELECT_BASE =
	          "SELECT " +
            "m.*, " +
            "u.id, " +
            "u.name, " +
            "u.type_id, " +
            "u.version, " +
            "u.user_status, " +
            "u.created, " +
            "sns.twitter_access_token, " +
            "sns.instagram_access_token, " +
			"sns.twitter_account_name, " +
			"sns.youtube_channel_url, " +
			"sns.youtube_channel_registered_count, " +
			"sns.tiktok_user_id, " +
			"sns.tiktok_follower_count ";

	  private static final String SQL_GENRE_TAG_BASE_MODEL =
               "SELECT g.* FROM user_genre_tag ug " +
                           "LEFT JOIN genre_tag g ON ug.tag_id = g.id " +
                           "WHERE ug.user_id = :userId " +
                             "AND ug.status = 1 AND g.status = 1 ";

	  private static final String SQL_CAST_GENRE_RELATION_BASE =
               "SELECT * FROM cast_genre_relation WHERE model_id = :modelId ";

	  private static final String SQL_CAST_EXTEND_WEBSITE_BASE =
               "SELECT * FROM extend_website WHERE model_id = :modelId ";

	  //ベースSQL（カウント選択句）
	  private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) FROM( SELECT u.id ";
	  private static final String SQL_SELECT_COUNT_BASE_END = ") count";

	  //検索ベースＳＱＬ（結合句）
	  private static final String SQL_FROM_BASE_USER =
			  "FROM user u " ;
	  //検索ベースＳＱＬ（条件句）
	  private static final String SQL_WHERE_BASE = " WHERE u.user_status = 1 ";

	private static final String SQL_WHERE_CLIENT = " AND m.is_open_profile = 1 ";

	private static final String SQL_WHERE_ALLIANCE = " AND tug.status = 1 ";

	  private static final String SQL_JOIN_USER_GENRE_TAG_TABLE = "INNER JOIN user_genre_tag ut ON ut.status = 1 AND m.user_id = ut.user_id ";

	  @Autowired
	  NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<SearchBijinModelDto> findBijinModelBySearchFilter(
			ModelSearchParamDto modelSearchParam,
			Pageable pageable
	) {
		Objects.requireNonNull(pageable);

		List<Long> userIds = new ArrayList<>();

		if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			userIds = jdbcTemplate.query(
					createUserSearchSqlTagId(modelSearchParam, false),
					getSearchParameter(modelSearchParam, (int) pageable.getOffset(), pageable.getPageSize()),
					(rs, rowNum) -> {
						return rs.getLong("id");
					});
		}

		return findAllBijinModelBySearch(modelSearchParam, pageable, userIds);
	}

		@Override
		public Page<SearchBijinModelDto> findBijinModelBySearchFilterAlliance(
				ModelSearchParamDto modelSearchParam,
				Long clientId,
				Pageable pageable,
				Byte typeId,
				Integer showCastOpenProfileFlg
		) {
			Objects.requireNonNull(pageable);

			List<Long> userIds = new ArrayList<>();

			if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
				userIds = jdbcTemplate.query(
						createUserSearchSqlTagIdAlliance(modelSearchParam.getTags(), false, typeId, modelSearchParam.getSearchType()),
						getSearchParameterAlliance(modelSearchParam, clientId, (int) pageable.getOffset(), pageable.getPageSize()),
						(rs, rowNum) -> {
							return rs.getLong("id");
						});
			}

			return findAllBijinModelBySearchAlliance(modelSearchParam, clientId, pageable, userIds, showCastOpenProfileFlg);
		}

	  @Override
	  public Page<SearchBijinModelDto> findAllBijinModelBySearch(
				ModelSearchParamDto modelSearchParam,
				Pageable pageable,
				List<Long> userIds) {
	      Objects.requireNonNull(pageable);

	      //userIdからモデルの取得
	      List<SearchBijinModelDto> dtoList = jdbcTemplate.query(
				  createTalentAndModelSearchSql((int) pageable.getOffset(), pageable.getPageSize(), false, modelSearchParam, userIds),
                  getSearchParameter(modelSearchParam, (int) pageable.getOffset(), pageable.getPageSize()),
	              (rs1, rowNum1) -> {
					Long organizerId = rs1.getLong("m.organizer_id");
					ProductionLogoDto logo = null;
					if (organizerId != null) {
						logo = productionLogoRepository.findProductionLogoByOrganizerId(organizerId);
					}

	            	  if(rs1.getLong("u.type_id") == 2){
	                		return new SearchBijinModelDto( new ModelDto(
								rs1.getLong("u.id"),
								rs1.getString("m.profile_code"),
								rs1.getString("m.bms_image_hash1"),
								rs1.getString("m.image2"),
								rs1.getString("m.image3"),
                                rs1.getString("m.image4"),
								rs1.getString("m.occupation"),
                                "",
								rs1.getDate("m.birthdate"),
								rs1.getByte("m.current_prefectures_id"),
                                rs1.getByte("m.prefecture_id"),
								rs1.getShort("m.height"),
								rs1.getByte("m.bust"),
								rs1.getByte("m.waist"),
								rs1.getByte("m.hip"),
								rs1.getString("m.shoe_size"),
								rs1.getByte("m.priority"),
								rs1.getString("m.special_skill"),
								rs1.getBoolean("m.has_model_experience"),
								rs1.getBoolean("m.has_acting_experience"),
								rs1.getString("m.performance"),
								rs1.getString("m.my_appeal"),
								Crypto.decrypt(rs1.getString("m.youtube_url")),
                                "",
                                "",
                                rs1.getString("m.facebook_friend_count") == null ? null : rs1.getInt("m.facebook_friend_count"),
                                rs1.getString("m.twitter_follower_count") == null ? null : rs1.getInt("m.twitter_follower_count"),
                                rs1.getString("m.instagram_follower_count") == null ? null : rs1.getInt("m.instagram_follower_count"),
								Crypto.decrypt(rs1.getString("m.blog_url")),
								rs1.getLong("u.version"),
								rs1.getString("u.name"),
    	                		"",
                                rs1.getString("m.average_response_time") == null ? null : rs1.getInt("m.average_response_time"),
                                rs1.getByte("m.average_evaluation"),
                                rs1.getInt("m.appointments"),
                                "",
                                "",
                                "",
                                "",
                                "",
                                "",
								null,
								rs1.getString("m.gender"),
								null,
								null,
								null,
								null,
								null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                rs1.getString("sns.twitter_account_name"),
								null,
                                Crypto.decrypt(rs1.getString("m.instagram_account")),
                                rs1.getByte("m.is_open_profile"),
                                null,
                                null,
                                null,
                                null,
                                null,
                        		jdbcTemplate.query(
                        			SQL_GENRE_TAG_BASE_MODEL,
									ImmutableMap.of("userId", rs1.getLong("m.user_id")),
									(rs2, rowNum2) -> {
                        				return new GenretagDto(
                        						rs2.getLong("id"),
												rs2.getString("name"),
												rs2.getString("main_img"),
												rs2.getByte("type_id"),
												rs2.getByte("status"),
												rs2.getTimestamp("upd_date"),
												rs2.getTimestamp("created"),
												rs2.getInt("display_area_public"),
												rs2.getInt("display_area_cast_management"),
												rs2.getInt("display_area_candidate_list"),
												rs2.getInt("display_area_search"),
												rs2.getByte("negative_flag")
										);
                        			}
                        		),
                                rs1.getLong("u.type_id"),
								rs1.getString("m.catch_copy"),
								rs1.getString("m.model_price"),
								rs1.getString("m.influencer_price"),
								rs1.getString("m.talent_price"),
								jdbcTemplate.query(
		                                  SQL_CAST_GENRE_RELATION_BASE,
		                                  ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
		                                  (rs3, rowNum3) -> {
		                                      return new CastGenreRelation(
		                                           rs3.getLong("model_id"),
		                                           rs3.getLong("genre_id"),
		                                           rs3.getTimestamp("created")

		                                      );
		                                  }
								),
								rs1.getLong("m.organizer_id")
							),
								rs1.getString("sns.twitter_access_token"),
								rs1.getString("sns.instagram_access_token"),
								rs1.getString("sns.youtube_channel_url"),
								rs1.getString("sns.youtube_channel_registered_count") == null ? null : rs1.getInt("sns.youtube_channel_registered_count"),
								rs1.getString("sns.tiktok_user_id"),
								rs1.getString("sns.tiktok_follower_count") == null ? null : rs1.getInt("sns.tiktok_follower_count"),
								logo,
								jdbcTemplate.query(
										SQL_CAST_EXTEND_WEBSITE_BASE,
										ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
										(rs4, rowNum4) -> {
											return new ExtendWebsite(
													rs4.getLong("id"),
													rs4.getLong("model_id"),
													rs4.getString("website_title"),
													rs4.getString("url"),
													rs4.getLong("follower_count")

											);
										}
								),
								rs1.getString("country")
							);
	            	  }else {
	                		return new SearchBijinModelDto( new TalentDto(
	                			rs1.getLong("u.id"),
								"talentToken",
								rs1.getLong("m.organizer_id"),
								rs1.getString("m.bms_image_hash1"),
								rs1.getString("m.bms_image_hash1"),
								rs1.getString("m.image2"),
								rs1.getString("m.image3"),
								rs1.getString("m.image4"),
								rs1.getByte("m.genre"),
                                Crypto.decrypt(rs1.getString("m.instagram_account")),
								rs1.getInt("m.twitter_follower_count"),
								rs1.getInt("m.instagram_follower_count"),
								rs1.getByte("m.reach"),
								rs1.getString("m.occupation"),
								rs1.getDate("m.birthdate"),
								rs1.getString("m.roots"),
								Crypto.decrypt(rs1.getString("m.blog_url")),
								Crypto.decrypt(rs1.getString("m.twitter_url")),
								Crypto.decrypt(rs1.getString("m.instagram_url")),
								Crypto.decrypt(rs1.getString("m.profile")),
								rs1.getLong("u.version"),
								rs1.getString("u.name"),
								rs1.getByte("u.type_id"),
								rs1.getInt("m.price"),
								rs1.getInt("m.height"),
								rs1.getString("m.average_response_time") == null ? null : rs1.getInt("m.average_response_time"),
								rs1.getByte("m.average_evaluation"),
                                rs1.getInt("m.appointments"),
                                rs1.getString("m.profile_code"),
                                rs1.getByte("m.current_prefectures_id"),
                                rs1.getString("m.catch_copy"),
								rs1.getString("m.model_price"),
								rs1.getString("m.influencer_price"),
								rs1.getString("m.talent_price"),
                                rs1.getString("sns.twitter_account_name"),
								jdbcTemplate.query(
	                             	SQL_GENRE_TAG_BASE_MODEL,
	                                	ImmutableMap.of("userId", rs1.getLong("m.user_id")),
	                                        (rs2, rowNum2) -> {
	                                            return new GenretagDto(
	                                                 rs2.getLong("id"),
	                                                 rs2.getString("name"),
													 rs2.getString("main_img"),
													 rs2.getByte("type_id"),
	                                                 rs2.getByte("status"),
	                                                 rs2.getTimestamp("upd_date"),
	                                                 rs2.getTimestamp("created"),
													 rs2.getInt("display_area_public"),
													 rs2.getInt("display_area_cast_management"),
													 rs2.getInt("display_area_candidate_list"),
													 rs2.getInt("display_area_search"),
													 rs2.getByte("negative_flag")
	                                            );
	                                        }
	                            ),
	                            jdbcTemplate.query(
			                        SQL_CAST_GENRE_RELATION_BASE,
			                            ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
			                                (rs3, rowNum3) -> {
			                                    return new CastGenreRelation(
			                                         rs3.getLong("model_id"),
			                                         rs3.getLong("genre_id"),
			                                         rs3.getTimestamp("created")
			                                    );
			                                }
								),
								rs1.getLong("m.organizer_id")
								),
								rs1.getString("sns.twitter_access_token"),
								rs1.getString("sns.instagram_access_token"),
								rs1.getString("sns.youtube_channel_url"),
								rs1.getString("sns.youtube_channel_registered_count") == null ? null : rs1.getInt("sns.youtube_channel_registered_count"),
								rs1.getString("sns.tiktok_user_id"),
								rs1.getString("sns.tiktok_follower_count") == null ? null : rs1.getInt("sns.tiktok_follower_count"),
								logo,
								jdbcTemplate.query(
										SQL_CAST_EXTEND_WEBSITE_BASE,
										ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
										(rs4, rowNum4) -> {
											return new ExtendWebsite(
													rs4.getLong("id"),
													rs4.getLong("model_id"),
													rs4.getString("website_title"),
													rs4.getString("url"),
													rs4.getLong("follower_count")

											);
										}
								),
								rs1.getString("country")
	                		);
	            	  }
	              });

		  Integer count = jdbcTemplate.queryForObject(
				  createTalentAndModelSearchSql(-1, -1, true, modelSearchParam, userIds),
                  getSearchParameter(modelSearchParam, -1, -1),
                  Integer.class);

      return new PageImpl<>(dtoList, pageable, count);
  }

		@Override
		public Page<SearchBijinModelDto> findAllBijinModelBySearchAlliance(
					ModelSearchParamDto modelSearchParam,
					Long clientId,
					Pageable pageable,
					List<Long> userIds,
					Integer showCastOpenProfileFlg) {
			Objects.requireNonNull(pageable);

			//userIdからモデルの取得
			List<SearchBijinModelDto> dtoList = jdbcTemplate.query(
					createTalentAndModelSearchSqlAlliance(modelSearchParam, clientId, (int) pageable.getOffset(), pageable.getPageSize(), false, userIds, showCastOpenProfileFlg),
					getSearchParameterAlliance(modelSearchParam, clientId, (int) pageable.getOffset(), pageable.getPageSize()),
					(rs1, rowNum1) -> {
						Long organizerId = rs1.getLong("m.organizer_id");
						ProductionLogoDto logo = null;
						if (organizerId != null) {
							logo = productionLogoRepository.findProductionLogoByOrganizerId(organizerId);
						}

						if(rs1.getLong("u.type_id") == 2){
								return new SearchBijinModelDto( new ModelDto(
									rs1.getLong("u.id"),
									rs1.getString("m.profile_code"),
									rs1.getString("m.bms_image_hash1"),
									rs1.getString("m.image2"),
									rs1.getString("m.image3"),
									rs1.getString("m.image4"),
									rs1.getString("m.occupation"),
									"",
									rs1.getDate("m.birthdate"),
									rs1.getByte("m.current_prefectures_id"),
									rs1.getByte("m.prefecture_id"),
									rs1.getShort("m.height"),
									rs1.getByte("m.bust"),
									rs1.getByte("m.waist"),
									rs1.getByte("m.hip"),
									rs1.getString("m.shoe_size"),
									rs1.getByte("m.priority"),
									rs1.getString("m.special_skill"),
									rs1.getBoolean("m.has_model_experience"),
									rs1.getBoolean("m.has_acting_experience"),
									rs1.getString("m.performance"),
									rs1.getString("m.my_appeal"),
									Crypto.decrypt(rs1.getString("m.youtube_url")),
									"",
									"",
									rs1.getString("m.facebook_friend_count") == null ? null : rs1.getInt("m.facebook_friend_count"),
									rs1.getString("m.twitter_follower_count") == null ? null : rs1.getInt("m.twitter_follower_count"),
									rs1.getString("m.instagram_follower_count") == null ? null : rs1.getInt("m.instagram_follower_count"),
									Crypto.decrypt(rs1.getString("m.blog_url")),
									rs1.getLong("u.version"),
									rs1.getString("u.name"),
									"",
									rs1.getString("m.average_response_time") == null ? null : rs1.getInt("m.average_response_time"),
									rs1.getByte("m.average_evaluation"),
									rs1.getInt("m.appointments"),
									"",
									"",
									"",
									"",
									"",
									"",
									null,
									rs1.getString("m.gender"),
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									null,
									rs1.getString("sns.twitter_account_name"),
									null,
									Crypto.decrypt(rs1.getString("m.instagram_account")),
									rs1.getByte("m.is_open_profile"),
									null,
									null,
									null,
									null,
									null,
									jdbcTemplate.query(
										SQL_GENRE_TAG_BASE_MODEL,
										ImmutableMap.of("userId", rs1.getLong("m.user_id")),
										(rs2, rowNum2) -> {
											return new GenretagDto(
													rs2.getLong("id"),
													rs2.getString("name"),
													rs2.getString("main_img"),
													rs2.getByte("type_id"),
													rs2.getByte("status"),
													rs2.getTimestamp("upd_date"),
													rs2.getTimestamp("created"),
													rs2.getInt("display_area_public"),
													rs2.getInt("display_area_cast_management"),
													rs2.getInt("display_area_candidate_list"),
													rs2.getInt("display_area_search"),
													rs2.getByte("negative_flag")
											);
										}
									),
									rs1.getLong("u.type_id"),
									rs1.getString("m.catch_copy"),
									rs1.getString("m.model_price"),
									rs1.getString("m.influencer_price"),
									rs1.getString("m.talent_price"),
									jdbcTemplate.query(
											SQL_CAST_GENRE_RELATION_BASE,
											ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
											(rs3, rowNum3) -> {
												return new CastGenreRelation(
													rs3.getLong("model_id"),
													rs3.getLong("genre_id"),
													rs3.getTimestamp("created")

												);
											}
									),
									rs1.getLong("m.organizer_id")
								),
								rs1.getString("sns.twitter_access_token"),
								rs1.getString("sns.instagram_access_token"),
								rs1.getString("sns.youtube_channel_url"),
								rs1.getString("sns.youtube_channel_registered_count") == null ? null : rs1.getInt("sns.youtube_channel_registered_count"),
								rs1.getString("sns.tiktok_user_id"),
								rs1.getString("sns.tiktok_follower_count") == null ? null : rs1.getInt("sns.tiktok_follower_count"),
								logo,
								jdbcTemplate.query(
										SQL_CAST_EXTEND_WEBSITE_BASE,
										ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
										(rs4, rowNum4) -> {
											return new ExtendWebsite(
													rs4.getLong("id"),
													rs4.getLong("model_id"),
													rs4.getString("website_title"),
													rs4.getString("url"),
													rs4.getLong("follower_count")
											);
										}
								),
								rs1.getString("country")
								);
						}else {
								return new SearchBijinModelDto( new TalentDto(
									rs1.getLong("u.id"),
									"talentToken",
									rs1.getLong("m.organizer_id"),
									rs1.getString("m.bms_image_hash1"),
									rs1.getString("m.bms_image_hash1"),
									rs1.getString("m.image2"),
									rs1.getString("m.image3"),
									rs1.getString("m.image4"),
									rs1.getByte("m.genre"),
									Crypto.decrypt(rs1.getString("m.instagram_account")),
									rs1.getInt("m.twitter_follower_count"),
									rs1.getInt("m.instagram_follower_count"),
									rs1.getByte("m.reach"),
									rs1.getString("m.occupation"),
									rs1.getDate("m.birthdate"),
									rs1.getString("m.roots"),
									Crypto.decrypt(rs1.getString("m.blog_url")),
									Crypto.decrypt(rs1.getString("m.twitter_url")),
									Crypto.decrypt(rs1.getString("m.instagram_url")),
									Crypto.decrypt(rs1.getString("m.profile")),
									rs1.getLong("u.version"),
									rs1.getString("u.name"),
									rs1.getByte("u.type_id"),
									rs1.getInt("m.price"),
									rs1.getInt("m.height"),
									rs1.getString("m.average_response_time") == null ? null : rs1.getInt("m.average_response_time"),
									rs1.getByte("m.average_evaluation"),
									rs1.getInt("m.appointments"),
									rs1.getString("m.profile_code"),
									rs1.getByte("m.current_prefectures_id"),
									rs1.getString("m.catch_copy"),
									rs1.getString("m.model_price"),
									rs1.getString("m.influencer_price"),
									rs1.getString("m.talent_price"),
									rs1.getString("sns.twitter_account_name"),
									jdbcTemplate.query(
										SQL_GENRE_TAG_BASE_MODEL,
											ImmutableMap.of("userId", rs1.getLong("m.user_id")),
												(rs2, rowNum2) -> {
													return new GenretagDto(
														rs2.getLong("id"),
														rs2.getString("name"),
														rs2.getString("main_img"),
														rs2.getByte("type_id"),
														rs2.getByte("status"),
														rs2.getTimestamp("upd_date"),
														rs2.getTimestamp("created"),
														rs2.getInt("display_area_public"),
														rs2.getInt("display_area_cast_management"),
														rs2.getInt("display_area_candidate_list"),
														rs2.getInt("display_area_search"),
														rs2.getByte("negative_flag")
													);
												}
									),
									jdbcTemplate.query(
										SQL_CAST_GENRE_RELATION_BASE,
											ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
												(rs3, rowNum3) -> {
													return new CastGenreRelation(
														rs3.getLong("model_id"),
														rs3.getLong("genre_id"),
														rs3.getTimestamp("created")
													);
												}
									),
									rs1.getLong("m.organizer_id")
									),
									rs1.getString("sns.twitter_access_token"),
									rs1.getString("sns.instagram_access_token"),
									rs1.getString("sns.youtube_channel_url"),
									rs1.getString("sns.youtube_channel_registered_count") == null ? null : rs1.getInt("sns.youtube_channel_registered_count"),
									rs1.getString("sns.tiktok_user_id"),
									rs1.getString("sns.tiktok_follower_count") == null ? null : rs1.getInt("sns.tiktok_follower_count"),
									logo,
									jdbcTemplate.query(
											SQL_CAST_EXTEND_WEBSITE_BASE,
											ImmutableMap.of("modelId", rs1.getLong("m.user_id")),
											(rs4, rowNum4) -> {
												return new ExtendWebsite(
														rs4.getLong("id"),
														rs4.getLong("model_id"),
														rs4.getString("website_title"),
														rs4.getString("url"),
														rs4.getLong("follower_count")

												);
											}
									),
									rs1.getString("country")
								);
						}
					});

			Integer count = jdbcTemplate.queryForObject(
					createTalentAndModelSearchSqlAlliance(modelSearchParam, clientId, -1, -1, true, userIds, showCastOpenProfileFlg),
					getSearchParameterAlliance(modelSearchParam, clientId, -1, -1),
					Integer.class);

		return new PageImpl<>(dtoList, pageable, count);
		}

	  /**
	   * 条件検索SQL作成
	   * @return SQL
	   */
	  private String createUserSearchSql(
			  ModelSearchParamDto modelSearchParam,
			  boolean isCount
	  ) {
		  String sql = "select * from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";

		  if (isCount) {
			  sql = "select count(*) from( select u.id from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";
		  }
		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
				  if (i == 0) {
					  sql += "(tg.id = " + modelSearchParam.getTags().get(i) + " ";
				  } else {
					  sql += "or tg.id = " + modelSearchParam.getTags().get(i) + " ";
				  }
			  }
			  sql += ") AND ";
		  }

		  sql += "ug.status = 1 ";

		  if (modelSearchParam.getSearchType() != null) {
			  sql += "AND u.type_id = " + modelSearchParam.getSearchType() + " ";
		  }

		  sql += "group by u.id having ";
		  sql += "count(*) >= " + 1;

		  if (isCount) {
			  sql += ") count";
		  }

		  return sql;
	  }

	  private String createUserSearchSqlAlliance(
			List<String> tagNames,
			boolean isCount,
			Byte typeId
	          ) {
	      String sql = "select * from (select tu.* from user tu inner join user_genre_tag tug on tu.id = tug.user_id inner join (select agt.tag_id from alliance_genre_tag agt inner join user ufa on agt.alliance_id = ufa.alliance_id where ufa.id = :clientId) tat on tat.tag_id = tug.tag_id) u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";

	      if(isCount){
	    	  sql = "select count(*) from( select u.id from (select tu.* from user tu inner join user_genre_tag tug on tu.id = tug.user_id inner join (select agt.tag_id from alliance_genre_tag agt inner join user ufa on agt.alliance_id = ufa.alliance_id where ufa.id = :clientId) tat on tat.tag_id = tug.tag_id) u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";
	      }
	      if(tagNames.size() > 0){
	    	  for(int i = 0;i < tagNames.size();i++){
	    	  	if(i == 0){
	    		  	sql += "(tg.name = '" + tagNames.get(i) + "' ";
	    	  	}else{
	    		  	sql += "or tg.name = '" + tagNames.get(i) + "' ";
	    	  	}
	      	}
	    	sql += ") AND ";
	      }

		  sql += "ug.status = 1 ";

		  if (typeId != null) {
		      sql += "AND u.type_id = " + typeId + " ";
		  }

	      sql += "group by u.id having ";
	      sql += "count(*) >= " + 1;

	      if(isCount){
	    	  sql += ") count";
	      }

	      return sql;
	  }

	/**
	 *
	 * @return
	 */
	private String createUserSearchSqlTagId(
			ModelSearchParamDto modelSearchParam,
			boolean isCount
	) {

		String sql = "select u.id from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";

		if (isCount) {
			sql = "select count(*) from( select u.id from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";
		}

		if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
				if (i == 0) {
					sql += "(tg.id = " + modelSearchParam.getTags().get(i) + " ";
				} else {
					sql += "or tg.id = " + modelSearchParam.getTags().get(i) + " ";
				}
			}
			sql += ") AND ";
		}

		sql += "ug.status = 1 ";

		sql += "group by u.id having ";

		// AND検索の場合は、指定タグ数と同等genre_tag数があること
		if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getSearchType() == 1) {
			sql += "count(*) >= 1";
		} else {
			sql += "count(*) >= " + modelSearchParam.getTags().size();
		}

		if(isCount){
			sql += ") count";
		}

		return sql;
	}

	private String createUserSearchSqlTagIdAlliance(
			List<Long> tags,
			boolean isCount,
			Byte typeId,
			Byte searchMethod
	) {

		String sql = "select u.id from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";

		if (isCount) {
			sql = "select count(*) from( select u.id from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ";
		}

		if (tags.size() > 0){
			for (int i = 0;i < tags.size(); i++){
				if (i == 0){
					sql += "(tg.id = " + tags.get(i) + " ";
				} else {
					sql += "or tg.id = " + tags.get(i) + " ";
				}
			}
			sql += ") AND ";
		}

		sql += "ug.status = 1 ";

		if (typeId != null) {
			sql += "AND u.type_id = " + typeId + " ";
		}

		sql += "group by u.id having ";

		// AND検索の場合は、指定タグ数と同等genre_tag数があること
		if (searchMethod == 1) {
			sql += "count(*) >= 1";
		} else {
			sql += "count(*) >= " + tags.size();
		}

		if(isCount){
			sql += ") count";
		}

		return sql;
	}

	  /**
	   * 条件検索SQL作成
	   * @return SQL
	   */
	  private String createTalentAndModelSearchSql(
			  int startLimit,
			  int endLimit,
			  boolean isCount,
			  ModelSearchParamDto modelSearchParam,
			  List<Long> userIds
	  ) {

		  int ageMin = Objects.isNull(modelSearchParam.getMinAge()) ? 0 : modelSearchParam.getMinAge();
		  int ageMax = Objects.isNull(modelSearchParam.getMaxAge()) ? 0 : modelSearchParam.getMaxAge();
		  int heightMin = Objects.isNull(modelSearchParam.getMinHeight()) ? 0 : modelSearchParam.getMinHeight();
		  int heightMax = Objects.isNull(modelSearchParam.getMaxHeight()) ? 0 : modelSearchParam.getMaxHeight();
		  int minInstagramFollower = Objects.isNull(modelSearchParam.getMinInstagramFollower()) ? 0 : modelSearchParam.getMinInstagramFollower();
		  int maxInstagramFollower = Objects.isNull(modelSearchParam.getMaxInstagramFollower()) ? 0 : modelSearchParam.getMaxInstagramFollower();
		  int minTwitterFollower = Objects.isNull(modelSearchParam.getMinTwitterFollower()) ? 0 : modelSearchParam.getMinTwitterFollower();
		  int maxTwitterFollower = Objects.isNull(modelSearchParam.getMaxTwitterFollower()) ? 0 : modelSearchParam.getMaxTwitterFollower();
		  int minTiktokFollower = Objects.isNull(modelSearchParam.getMinTiktokFollower()) ? 0 : modelSearchParam.getMinTiktokFollower();
		  int maxTiktokFollower = Objects.isNull(modelSearchParam.getMaxTiktokFollower()) ? 0 : modelSearchParam.getMaxTiktokFollower();
		  int minYoutubeFollower = Objects.isNull(modelSearchParam.getMinYoutubeFollower()) ? 0 : modelSearchParam.getMinYoutubeFollower();
		  int maxYoutubeFollower = Objects.isNull(modelSearchParam.getMaxYoutubeFollower()) ? 0 : modelSearchParam.getMaxYoutubeFollower();

		  String sql = SQL_SELECT_BASE;

		  if (isCount) {
			  sql = SQL_SELECT_COUNT_BASE_START;
		  }

		  sql += SQL_FROM_BASE_USER;

		  sql += "LEFT JOIN model m ON m.user_id = u.id LEFT JOIN cast_use_count ca ON ca.model_id = u.id LEFT JOIN sns ON m.user_id = sns.model_id LEFT JOIN cast_genre_relation cgr ON m.user_id = cgr.model_id LEFT JOIN extend_website ew ON ew.model_id = m.user_id ";

		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  sql += SQL_JOIN_USER_GENRE_TAG_TABLE;
		  }

		  sql += SQL_WHERE_BASE + SQL_WHERE_CLIENT;

		  if (modelSearchParam.getBelong() != null) {
			  if (modelSearchParam.getBelong() == 1) {
				  sql += " AND m.organizer_id IS NOT  NULL ";
			  } else if (modelSearchParam.getBelong() == 2) {
				  sql += " AND m.organizer_id IS NULL AND m.is_production_affiliation = 0 ";
			  } else if (modelSearchParam.getBelong() == 3) {
				  sql += " AND (  m.organizer_id IS NOT  NULL OR (m.organizer_id IS NULL AND m.is_production_affiliation = 0 ) ) ";
			  }
		  }

		  String heightSql1 = "( m.height >= :heightMin AND m.height <= :heightMax ) ";
		  String heightSql2 = "( m.height >= :heightMin ) ";
		  String heightSql3 = "( m.height <= :heightMax ) ";

		  String isYoutubeUrlSql = "( m.youtube_url IS NOT NULL ) ";

		  String ageSql1 = "((YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin AND (YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ) ";
		  String ageSql2 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin ";
		  String ageSql3 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ";

		  String instagramFollowerCountBetween = "( m.instagram_follower_count >= :instagramFollowerMin AND m.instagram_follower_count <= :instagramFollowerMax ) ";
		  String instagramFollowerCountGreaterThan = "( m.instagram_follower_count >= :instagramFollowerMin ) ";
		  String instagramFollowerCountLessThan = "( m.instagram_follower_count <= :instagramFollowerMax ) ";

		  String twitterFollowerCountBetween = "( m.twitter_follower_count >= :twitterFollowerMin AND m.twitter_follower_count <= :twitterFollowerMax ) ";
		  String twitterFollowerCountGreaterThan = "( m.twitter_follower_count >= :twitterFollowerMin ) ";
		  String twitterFollowerCountLessThan = "( m.twitter_follower_count <= :twitterFollowerMax ) ";

		  String tiktokFollowerCountBetween = "( sns.tiktok_follower_count >= :tiktokFollowerMin AND sns.tiktok_follower_count <= :tiktokFollowerMax ) ";
		  String tiktokFollowerCountGreaterThan = "( sns.tiktok_follower_count >= :tiktokFollowerMin ) ";
		  String tiktokFollowerCountLessThan = "( sns.tiktok_follower_count <= :tiktokFollowerMax ) ";

		  String youtubeFollowerCountBetween = "( sns.youtube_channel_registered_count >= :youtubeFollowerMin AND sns.youtube_channel_registered_count <= :youtubeFollowerMax ) ";
		  String youtubeFollowerCountGreaterThan = "( sns.youtube_channel_registered_count >= :youtubeFollowerMin ) ";
		  String youtubeFollowerCountLessThan = "( sns.youtube_channel_registered_count <= :youtubeFollowerMax ) ";

		  List<String> whereList = new ArrayList<>();
		  if (heightMin != 0 && heightMax != 0) {
			  whereList.add(heightSql1);
		  } else {
			  if (heightMin != 0) {
				  whereList.add(heightSql2);
			  }
			  if (heightMax != 0) {
				  whereList.add(heightSql3);
			  }
		  }

		  if (ageMin != 0 && ageMax != 0) {
			  whereList.add(ageSql1);
		  } else {
			  if (ageMin != 0) {
				  whereList.add(ageSql2);
			  }
			  if (ageMax != 0) {
				  whereList.add(ageSql3);
			  }
		  }

		  if (minInstagramFollower != 0 && maxInstagramFollower != 0) {
			  whereList.add(instagramFollowerCountBetween);
		  } else {
			  if (minInstagramFollower != 0) {
				  whereList.add(instagramFollowerCountGreaterThan);
			  }
			  if (maxInstagramFollower != 0) {
				  whereList.add(instagramFollowerCountLessThan);
			  }
		  }

		  if (minTwitterFollower != 0 && maxTwitterFollower != 0) {
			  whereList.add(twitterFollowerCountBetween);
		  } else {
			  if (minTwitterFollower != 0) {
				  whereList.add(twitterFollowerCountGreaterThan);
			  }
			  if (maxTwitterFollower != 0) {
				  whereList.add(twitterFollowerCountLessThan);
			  }
		  }

		  if (minTiktokFollower != 0 && maxTiktokFollower != 0) {
			  whereList.add(tiktokFollowerCountBetween);
		  } else {
			  if (minTiktokFollower != 0) {
				  whereList.add(tiktokFollowerCountGreaterThan);
			  }
			  if (maxTiktokFollower != 0) {
				  whereList.add(tiktokFollowerCountLessThan);
			  }
		  }

		  if (minYoutubeFollower != 0 && maxYoutubeFollower != 0) {
			  whereList.add(youtubeFollowerCountBetween);
		  } else {
			  if (minYoutubeFollower != 0) {
				  whereList.add(youtubeFollowerCountGreaterThan);
			  }
			  if (maxYoutubeFollower != 0) {
				  whereList.add(youtubeFollowerCountLessThan);
			  }
		  }

		  StringBuilder userIdSql = new StringBuilder("(");
		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  if (userIds.size() > 0) {
				  for (int i = 0; i < userIds.size(); i++) {
					  if (i > 0) {
						  userIdSql.append("OR ");
					  }
					  userIdSql.append("u.id = ").append(userIds.get(i)).append(" ");
				  }
				  userIdSql.append(") ");
			  } else if (Objects.nonNull(modelSearchParam.getTags())) {
				  userIdSql.append("u.id = 0)");
			  }
			  whereList.add(userIdSql.toString());
		  }

		  String occupationSql = "";
		  List<String> occupationQueryList = new ArrayList<>();
		  if (Objects.nonNull(modelSearchParam.getOccupationList()) && modelSearchParam.getOccupationList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getOccupationList().size(); i++) {
				  if (modelSearchParam.getOccupationList().get(i).equals("学生")) {
					  for (int j = 0; j < Constants.Model.STUDENT_TYPE_LIST.length; j++) {
						  occupationQueryList.add("m.occupation LIKE '%" + Constants.Model.STUDENT_TYPE_LIST[j] + "%' ");
					  }
				  } else if (modelSearchParam.getOccupationList().get(i).equals("その他")) {
					  occupationQueryList.add("m.occupation LIKE '%その他%' ");
					  occupationQueryList.add("m.occupation is null ");
					  occupationQueryList.add("m.occupation = '' ");
				  } else {
					  occupationQueryList.add("m.occupation LIKE '%" + modelSearchParam.getOccupationList().get(i) + "%' ");
				  }
			  }
			  if (occupationQueryList.size() > 0) {
				  for (int i = 0; i < occupationQueryList.size(); i++) {
					  if (i == 0) {
						  occupationSql += " ( " + occupationQueryList.get(i);
					  } else {
						  occupationSql += " OR " + occupationQueryList.get(i);
					  }
				  }
				  occupationSql += ") ";
			  }
			  whereList.add(occupationSql);
		  }

		  String performanceSql = "";
		  if (Objects.nonNull(modelSearchParam.getPerformanceList()) && modelSearchParam.getPerformanceList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getPerformanceList().size(); i++) {
				  if (i == 0) {
					  performanceSql += "(m.experience LIKE '%" + modelSearchParam.getPerformanceList().get(i) + "%' ";
				  } else {
					  performanceSql += "OR m.experience LIKE '%" + modelSearchParam.getPerformanceList().get(i) + "%' ";
				  }
			  }
			  performanceSql += ") ";
			  whereList.add(performanceSql);
		  }

		  if (Objects.nonNull(modelSearchParam.getCountryList()) && modelSearchParam.getCountryList().size() > 0) {
			  whereList.add(getCountryPrefectureSearchSql(modelSearchParam.getCountryList(), modelSearchParam.getCurrentPrefectureList()) + " ");
		  }

		  String bornPrefectureIdSql = "";
		  if (Objects.nonNull(modelSearchParam.getBornPrefectureList()) && modelSearchParam.getBornPrefectureList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getBornPrefectureList().size(); i++) {
				  if (i == 0) {
					  bornPrefectureIdSql += "(m.prefecture_id = " + modelSearchParam.getBornPrefectureList().get(i) + " ";
				  } else {
					  bornPrefectureIdSql += "OR m.prefecture_id = " + modelSearchParam.getBornPrefectureList().get(i) + " ";
				  }
			  }
			  bornPrefectureIdSql += ") ";
			  whereList.add(bornPrefectureIdSql);
		  }

		  String freewordSearchSql = "";
		  if (!StringUtils.isBlank(modelSearchParam.getKeyword())) {
			  freewordSearchSql =
					  " ( u.name LIKE :keyword " +
							  "OR m.profile_code LIKE :keyword " +
							  "OR m.performance LIKE :keyword " +
							  "OR m.my_appeal LIKE :keyword " +
							  "OR m.experience LIKE :keyword " +
							  "OR sns.tiktok_user_id LIKE :keyword " +
							  "OR sns.twitter_account_name LIKE :keyword " +
							  "OR CONVERT(\n" +
							  "              AES_DECRYPT(\n" +
							  "                      FROM_BASE64(instagram_account)\n" +
							  "                  , :secretKey\n" +
							  "                  )\n" +
							  "              USING utf8\n" +
							  "          ) like :keyword " +
							  ") ";
			  whereList.add(freewordSearchSql);
		  }

		  if (modelSearchParam.getIsYoutubeUrl()) {
			  whereList.add(isYoutubeUrlSql);
		  }

		  if (whereList.size() > 0) {
			  for (int i = 0; i < whereList.size(); i++) {
				  if (i == 0) {
					  sql += "AND (" + whereList.get(i);
				  } else {
					  sql += "AND " + whereList.get(i);
				  }
			  }
			  sql += ") ";
		  }

		  //性別絞り込み
		  if (Objects.nonNull(modelSearchParam.getGenderList()) && modelSearchParam.getGenderList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getGenderList().size(); i++) {
				  if (i == 0) {
					  sql += "AND ( m.gender = '" + modelSearchParam.getGenderList().get(i) + "' ";
				  } else {
					  sql += "OR m.gender = '" + modelSearchParam.getGenderList().get(i) + "' ";
				  }
			  }
			  sql += ") ";
		  }

		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
				  if (i == 0) {
					  sql += "AND (ut.tag_id = " + ":tagId" + i + " ";
				  } else {
					  sql += "OR ut.tag_id = " + ":tagId" + i + " ";
				  }
			  }
			  sql += ") ";
		  }

		  sql += " GROUP BY u.id HAVING ";

		  if (modelSearchParam.getSearchType() == 1) {
			  sql += "count(*) >= 1 ";
		  } else {
			  if (Objects.nonNull(modelSearchParam.getTags())) {
				  sql += "count(*) >= " + modelSearchParam.getTags().size() + " ";
			  } else {
				  sql += "count(*) >= 0 " + " ";
			  }
		  }

		  if (Objects.nonNull(modelSearchParam.getSortColumn()) && Objects.nonNull(modelSearchParam.getOrder())) {
			  if (modelSearchParam.getSortColumn().equals("m.average_response_time") && modelSearchParam.getOrder().equals("asc")) {
				  sql += "ORDER BY " + modelSearchParam.getSortColumn() + " IS NULL ASC,(CASE " + modelSearchParam.getSortColumn() + " WHEN 0 THEN 9999 ELSE " + modelSearchParam.getSortColumn() + " END) ASC, " + modelSearchParam.getSortColumn() + " " + modelSearchParam.getOrder();
			  } else if (modelSearchParam.getSortColumn().equals("ew.follower_count")) {
				  sql += "ORDER BY MAX(" + modelSearchParam.getSortColumn() + ") " + modelSearchParam.getOrder() + ", u.created DESC ";
			  } else if (!modelSearchParam.getSortColumn().equals("u.created")) {
				  sql += "ORDER BY " + modelSearchParam.getSortColumn() + " " + modelSearchParam.getOrder() + ", u.created DESC ";
			  } else {
				  sql += "ORDER BY " + modelSearchParam.getSortColumn() + " " + modelSearchParam.getOrder();
			  }
		  }

		  if (startLimit > -1 && endLimit > -1) {
			  sql += " LIMIT :startLimit, :endLimit ";
		  }

		  if (isCount) {
			  sql += SQL_SELECT_COUNT_BASE_END;
		  }

		  return sql;
	  }

	/**
	 * Get country and prefecture sql
	 * @param countryList list of string countries
	 * @param currentPrefectureId list of current prefecture values
	 * @return country and prefecture sql where condition
	 */
	private String getCountryPrefectureSearchSql(List<String> countryList, List<Long> currentPrefectureId) {
		StringBuilder countrySql = new StringBuilder();
		  for (int i = 0; i < countryList.size(); i++) {
			  String country = countryList.get(i);
			  if (i == 0) {
				  countrySql.append("(");
			  } else {
				  countrySql.append("OR ");
			  }
			  countrySql.append("m.country = '").append(country).append("' ");
			  if (country.equals(Constants.Country.JAPAN) && Objects.nonNull(currentPrefectureId) && currentPrefectureId.size() > 0) {
				  StringBuilder currentPrefectureIdSql = new StringBuilder();
				  for (int prefectureIndex = 0; prefectureIndex < currentPrefectureId.size(); prefectureIndex++) {
					  if (prefectureIndex == 0) {
						  currentPrefectureIdSql.append("AND (");
					  } else {
						  currentPrefectureIdSql.append("OR ");
					  }
					  currentPrefectureIdSql.append("m.current_prefectures_id = ").append(currentPrefectureId.get(prefectureIndex)).append(" ");
				  }
				  currentPrefectureIdSql.append(")");
				  countrySql.append(currentPrefectureIdSql);
			  }
		  }
		  countrySql.append(") ");
		  return countrySql.toString();
	  }

	  /**
	   * 条件検索SQL作成
	   * @return SQL
	   */
	  private String createTalentAndModelSearchSqlAlliance(
			  ModelSearchParamDto modelSearchParam,
			  Long clientId,
			  int startLimit,
			  int endLimit,
			  boolean isCount,
			  List<Long> userIds,
			  Integer showCastOpenProfileFlg
	  ) {
		  int ageMin = Objects.isNull(modelSearchParam.getMinAge()) ? 0 : modelSearchParam.getMinAge();
		  int ageMax = Objects.isNull(modelSearchParam.getMaxAge()) ? 0 : modelSearchParam.getMaxAge();
		  int heightMin = Objects.isNull(modelSearchParam.getMinHeight()) ? 0 : modelSearchParam.getMinHeight();
		  int heightMax = Objects.isNull(modelSearchParam.getMaxHeight()) ? 0 : modelSearchParam.getMaxHeight();
		  int minInstagramFollower = Objects.isNull(modelSearchParam.getMinInstagramFollower()) ? 0 : modelSearchParam.getMinInstagramFollower();
		  int maxInstagramFollower = Objects.isNull(modelSearchParam.getMaxInstagramFollower()) ? 0 : modelSearchParam.getMaxInstagramFollower();
		  int minTwitterFollower = Objects.isNull(modelSearchParam.getMinTwitterFollower()) ? 0 : modelSearchParam.getMinTwitterFollower();
		  int maxTwitterFollower = Objects.isNull(modelSearchParam.getMaxTwitterFollower()) ? 0 : modelSearchParam.getMaxTwitterFollower();
		  int minTiktokFollower = Objects.isNull(modelSearchParam.getMinTiktokFollower()) ? 0 : modelSearchParam.getMinTiktokFollower();
		  int maxTiktokFollower = Objects.isNull(modelSearchParam.getMaxTiktokFollower()) ? 0 : modelSearchParam.getMaxTiktokFollower();
		  int minYoutubeFollower = Objects.isNull(modelSearchParam.getMinYoutubeFollower()) ? 0 : modelSearchParam.getMinYoutubeFollower();
		  int maxYoutubeFollower = Objects.isNull(modelSearchParam.getMaxYoutubeFollower()) ? 0 : modelSearchParam.getMaxYoutubeFollower();

		  String sql = SQL_SELECT_BASE;

		  if (isCount) {
			  sql = SQL_SELECT_COUNT_BASE_START;
		  }

		  sql += SQL_FROM_BASE_USER;

		  sql += "LEFT JOIN model m ON m.user_id = u.id LEFT JOIN cast_use_count ca ON ca.model_id = u.id LEFT JOIN sns ON m.user_id = sns.model_id LEFT JOIN cast_genre_relation cgr ON m.user_id = cgr.model_id LEFT JOIN extend_website ew ON m.user_id = ew.model_id ";

		  sql += " inner join user_genre_tag tug on u.id = tug.user_id inner join ( select agt.tag_id from alliance_genre_tag agt inner join user ufa on agt.alliance_id = ufa.alliance_id where ufa.id = :clientId) tat on tat.tag_id = tug.tag_id ";

		  sql += SQL_WHERE_BASE + SQL_WHERE_ALLIANCE;

		  if (modelSearchParam.getBelong() != null) {
			  if (modelSearchParam.getBelong() == 1) {
				  sql += " AND m.organizer_id IS NOT  NULL ";
			  } else if (modelSearchParam.getBelong() == 2) {
				  sql += " AND m.organizer_id IS NULL AND m.is_production_affiliation = 0 ";
			  } else if (modelSearchParam.getBelong() == 3) {
				  sql += " AND (  m.organizer_id IS NOT  NULL OR (m.organizer_id IS NULL AND m.is_production_affiliation = 0 ) ) ";
			  }
		  }

		  if (Objects.nonNull(showCastOpenProfileFlg) && showCastOpenProfileFlg == 0) {
			  sql += " AND m.is_open_profile = 1 ";
		  }

		  String heightSql1 = "( m.height >= :heightMin AND m.height <= :heightMax ) ";
		  String heightSql2 = "( m.height >= :heightMin ) ";
		  String heightSql3 = "( m.height <= :heightMax ) ";

		  String isYoutubeUrlSql = "( m.youtube_url IS NOT NULL ) ";

		  String ageSql1 = "((YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin AND (YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ) ";
		  String ageSql2 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin ";
		  String ageSql3 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ";

		  String instagramFollowerCountBetween = "( m.instagram_follower_count >= :instagramFollowerMin AND m.instagram_follower_count <= :instagramFollowerMax ) ";
		  String instagramFollowerCountGreaterThan = "( m.instagram_follower_count >= :instagramFollowerMin ) ";
		  String instagramFollowerCountLessThan = "( m.instagram_follower_count <= :instagramFollowerMax ) ";

		  String twitterFollowerCountBetween = "( m.twitter_follower_count >= :twitterFollowerMin AND m.twitter_follower_count <= :twitterFollowerMax ) ";
		  String twitterFollowerCountGreaterThan = "( m.twitter_follower_count >= :twitterFollowerMin ) ";
		  String twitterFollowerCountLessThan = "( m.twitter_follower_count <= :twitterFollowerMax ) ";

		  String tiktokFollowerCountBetween = "( sns.tiktok_follower_count >= :tiktokFollowerMin AND sns.tiktok_follower_count <= :tiktokFollowerMax ) ";
		  String tiktokFollowerCountGreaterThan = "( sns.tiktok_follower_count >= :tiktokFollowerMin ) ";
		  String tiktokFollowerCountLessThan = "( sns.tiktok_follower_count <= :tiktokFollowerMax ) ";

		  String youtubeFollowerCountBetween = "( sns.youtube_channel_registered_count >= :youtubeFollowerMin AND sns.youtube_channel_registered_count <= :youtubeFollowerMax ) ";
		  String youtubeFollowerCountGreaterThan = "( sns.youtube_channel_registered_count >= :youtubeFollowerMin ) ";
		  String youtubeFollowerCountLessThan = "( sns.youtube_channel_registered_count <= :youtubeFollowerMax ) ";

		  List<String> whereList = new ArrayList<>();
		  if (heightMin != 0 && heightMax != 0) {
			  whereList.add(heightSql1);
		  } else {
			  if (heightMin != 0) {
				  whereList.add(heightSql2);
			  }
			  if (heightMax != 0) {
				  whereList.add(heightSql3);
			  }
		  }

		  if (ageMin != 0 && ageMax != 0) {
			  whereList.add(ageSql1);
		  } else {
			  if (ageMin != 0) {
				  whereList.add(ageSql2);
			  }
			  if (ageMax != 0) {
				  whereList.add(ageSql3);
			  }
		  }

		  if (minInstagramFollower != 0 && maxInstagramFollower != 0) {
			  whereList.add(instagramFollowerCountBetween);
		  } else {
			  if (minInstagramFollower != 0) {
				  whereList.add(instagramFollowerCountGreaterThan);
			  }
			  if (maxInstagramFollower != 0) {
				  whereList.add(instagramFollowerCountLessThan);
			  }
		  }

		  if (minTwitterFollower != 0 && maxTwitterFollower != 0) {
			  whereList.add(twitterFollowerCountBetween);
		  } else {
			  if (minTwitterFollower != 0) {
				  whereList.add(twitterFollowerCountGreaterThan);
			  }
			  if (maxTwitterFollower != 0) {
				  whereList.add(twitterFollowerCountLessThan);
			  }
		  }

		  if (minTiktokFollower != 0 && maxTiktokFollower != 0) {
			  whereList.add(tiktokFollowerCountBetween);
		  } else {
			  if (minTiktokFollower != 0) {
				  whereList.add(tiktokFollowerCountGreaterThan);
			  }
			  if (maxTiktokFollower != 0) {
				  whereList.add(tiktokFollowerCountLessThan);
			  }
		  }

		  if (minYoutubeFollower != 0 && maxYoutubeFollower != 0) {
			  whereList.add(youtubeFollowerCountBetween);
		  } else {
			  if (minYoutubeFollower != 0) {
				  whereList.add(youtubeFollowerCountGreaterThan);
			  }
			  if (maxYoutubeFollower != 0) {
				  whereList.add(youtubeFollowerCountLessThan);
			  }
		  }

		  StringBuilder userIdSql = new StringBuilder("(");
		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  if (userIds.size() > 0) {
				  for (int i = 0; i < userIds.size(); i++) {
					  if (i > 0) {
						  userIdSql.append("OR ");
					  }
					  userIdSql.append("u.id = ").append(userIds.get(i)).append(" ");
				  }
				  userIdSql.append(") ");
			  } else if (Objects.nonNull(modelSearchParam.getTags())) {
				  userIdSql.append("u.id = 0)");
			  }
			  whereList.add(userIdSql.toString());
		  }

		  String occupationSql = "";
		  List<String> occupationQueryList = new ArrayList<>();
		  if (Objects.nonNull(modelSearchParam.getOccupationList()) && modelSearchParam.getOccupationList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getOccupationList().size(); i++) {
				  if (modelSearchParam.getOccupationList().get(i).equals("学生")) {
					  for (int j = 0; j < Constants.Model.STUDENT_TYPE_LIST.length; j++) {
						  occupationQueryList.add("m.occupation LIKE '%" + Constants.Model.STUDENT_TYPE_LIST[j] + "%' ");
					  }
				  } else if (modelSearchParam.getOccupationList().get(i).equals("その他")) {
					  occupationQueryList.add("m.occupation LIKE '%その他%' ");
					  occupationQueryList.add("m.occupation is null ");
					  occupationQueryList.add("m.occupation = '' ");
				  } else {
					  occupationQueryList.add("m.occupation LIKE '%" + modelSearchParam.getOccupationList().get(i) + "%' ");
				  }
			  }
			  if (occupationQueryList.size() > 0) {
				  for (int i = 0; i < occupationQueryList.size(); i++) {
					  if (i == 0) {
						  occupationSql += " ( " + occupationQueryList.get(i);
					  } else {
						  occupationSql += " OR " + occupationQueryList.get(i);
					  }
				  }
				  occupationSql += ") ";
			  }
			  whereList.add(occupationSql);
		  }

		  String performanceSql = "";
		  if (Objects.nonNull(modelSearchParam.getPerformanceList()) && modelSearchParam.getPerformanceList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getPerformanceList().size(); i++) {
				  if (i == 0) {
					  performanceSql += "(m.experience LIKE '%" + modelSearchParam.getPerformanceList().get(i) + "%' ";
				  } else {
					  performanceSql += "OR m.experience LIKE '%" + modelSearchParam.getPerformanceList().get(i) + "%' ";
				  }
			  }
			  performanceSql += ") ";
			  whereList.add(performanceSql);
		  }

		  if (Objects.nonNull(modelSearchParam.getCountryList()) && modelSearchParam.getCountryList().size() > 0) {
			  whereList.add(getCountryPrefectureSearchSql(modelSearchParam.getCountryList(), modelSearchParam.getCurrentPrefectureList()) + " ");
		  }

		  String bornPrefectureIdSql = "";
		  if (Objects.nonNull(modelSearchParam.getBornPrefectureList()) && modelSearchParam.getBornPrefectureList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getBornPrefectureList().size(); i++) {
				  if (i == 0) {
					  bornPrefectureIdSql += "(m.prefecture_id = " + modelSearchParam.getBornPrefectureList().get(i) + " ";
				  } else {
					  bornPrefectureIdSql += "OR m.prefecture_id = " + modelSearchParam.getBornPrefectureList().get(i) + " ";
				  }
			  }
			  bornPrefectureIdSql += ") ";
			  whereList.add(bornPrefectureIdSql);
		  }

		  String freewordSearchSql = "";
		  if (!StringUtils.isBlank(modelSearchParam.getKeyword())) {
			  freewordSearchSql =
					  " ( u.name LIKE :keyword " +
							  "OR m.profile_code LIKE :keyword " +
							  "OR m.performance LIKE :keyword " +
							  "OR m.my_appeal LIKE :keyword " +
							  "OR m.experience LIKE :keyword " +
							  "OR sns.tiktok_user_id LIKE :keyword " +
							  "OR sns.twitter_account_name LIKE :keyword " +
							  "OR CONVERT(\n" +
							  "              AES_DECRYPT(\n" +
							  "                      FROM_BASE64(instagram_account)\n" +
							  "                  , :secretKey\n" +
							  "                  )\n" +
							  "              USING utf8\n" +
							  "          ) like :keyword " +
							  ") ";
			  whereList.add(freewordSearchSql);
		  }

		  if (modelSearchParam.getIsYoutubeUrl()) {
			  whereList.add(isYoutubeUrlSql);
		  }

		  if (whereList.size() > 0) {
			  for (int i = 0; i < whereList.size(); i++) {
				  if (i == 0) {
					  sql += "AND (" + whereList.get(i);
				  } else {
					  sql += "AND " + whereList.get(i);
				  }
			  }
			  sql += ") ";
		  }

		  //性別絞り込み
		  if (Objects.nonNull(modelSearchParam.getGenderList()) && modelSearchParam.getGenderList().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getGenderList().size(); i++) {
				  if (i == 0) {
					  sql += "AND ( m.gender = '" + modelSearchParam.getGenderList().get(i) + "' ";
				  } else {
					  sql += "OR m.gender = '" + modelSearchParam.getGenderList().get(i) + "' ";
				  }
			  }
			  sql += ") ";
		  }

		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
				  if (i == 0) {
					  sql += "AND (tug.tag_id = " + ":tagId" + i + " ";
				  } else {
					  sql += "OR tug.tag_id = " + ":tagId" + i + " ";
				  }
			  }
			  sql += ") ";
		  }

		  sql += " GROUP BY u.id HAVING ";

		  if (modelSearchParam.getSearchType() == 1) {
			  sql += "count(*) >= 1 ";
		  } else {
			  if (Objects.nonNull(modelSearchParam.getTags())) {
				  sql += "count(*) >= " + modelSearchParam.getTags().size() + " ";
			  } else {
				  sql += "count(*) >= 0 " + " ";
			  }
		  }

		  if (Objects.nonNull(modelSearchParam.getSortColumn()) && Objects.nonNull(modelSearchParam.getOrder())) {
			  if (modelSearchParam.getSortColumn().equals("m.average_response_time") && modelSearchParam.getOrder().equals("asc")) {
				  sql += "ORDER BY " + modelSearchParam.getSortColumn() + " IS NULL ASC,(CASE " + modelSearchParam.getSortColumn() + " WHEN 0 THEN 9999 ELSE " + modelSearchParam.getSortColumn() + " END) ASC, " + modelSearchParam.getSortColumn() + " " + modelSearchParam.getOrder();
			  } else if (!modelSearchParam.getSortColumn().equals("u.created")) {
				  sql += "ORDER BY " + modelSearchParam.getSortColumn() + " " + modelSearchParam.getOrder() + ", u.created DESC ";
			  } else {
				  sql += "ORDER BY " + modelSearchParam.getSortColumn() + " " + modelSearchParam.getOrder();
			  }
		  }

		  if (startLimit > -1 && endLimit > -1) {
			  sql += " LIMIT :startLimit, :endLimit ";
		  }

		  if (isCount) {
			  sql += SQL_SELECT_COUNT_BASE_END;
		  }

		  return sql;
	  }

	  /**
	   * 条件検索パラメータ取得
	   * @return
	   */
	  private ImmutableMap<String, Object> getSearchParameter(
			  ModelSearchParamDto modelSearchParam,
			  int startLimit,
			  int endLimit
	  ) {
	      ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		  int ageMin = Objects.isNull(modelSearchParam.getMinAge()) ? 0 : modelSearchParam.getMinAge();
		  int ageMax = Objects.isNull(modelSearchParam.getMaxAge()) ? 0 : modelSearchParam.getMaxAge();
		  int heightMin = Objects.isNull(modelSearchParam.getMinHeight()) ? 0 : modelSearchParam.getMinHeight();
		  int heightMax = Objects.isNull(modelSearchParam.getMaxHeight()) ? 0 : modelSearchParam.getMaxHeight();
		  int minInstagramFollower = Objects.isNull(modelSearchParam.getMinInstagramFollower()) ? 0 : modelSearchParam.getMinInstagramFollower();
		  int maxInstagramFollower = Objects.isNull(modelSearchParam.getMaxInstagramFollower()) ? 0 : modelSearchParam.getMaxInstagramFollower();
		  int minTwitterFollower = Objects.isNull(modelSearchParam.getMinTwitterFollower()) ? 0 : modelSearchParam.getMinTwitterFollower();
		  int maxTwitterFollower = Objects.isNull(modelSearchParam.getMaxTwitterFollower()) ? 0 : modelSearchParam.getMaxTwitterFollower();
		  int minTiktokFollower = Objects.isNull(modelSearchParam.getMinTiktokFollower()) ? 0 : modelSearchParam.getMinTiktokFollower();
		  int maxTiktokFollower = Objects.isNull(modelSearchParam.getMaxTiktokFollower()) ? 0 : modelSearchParam.getMaxTiktokFollower();
		  int minYoutubeFollower = Objects.isNull(modelSearchParam.getMinYoutubeFollower()) ? 0 : modelSearchParam.getMinYoutubeFollower();
		  int maxYoutubeFollower = Objects.isNull(modelSearchParam.getMaxYoutubeFollower()) ? 0 : modelSearchParam.getMaxYoutubeFollower();

	      if (heightMin != 0) {
	          builder.put("heightMin", heightMin);
	      }

	      if (heightMax != 0) {
	          builder.put("heightMax", heightMax);
	      }

	      if (ageMin != 0) {
	          builder.put("ageMin", ageMin);
	      }

	      if (ageMax != 0) {
	          builder.put("ageMax", ageMax);
	      }

		  if (minInstagramFollower != 0) {
			  builder.put("instagramFollowerMin", minInstagramFollower);
		  }

		  if (maxInstagramFollower != 0) {
			  builder.put("instagramFollowerMax", maxInstagramFollower);
		  }

		  if (minTwitterFollower != 0) {
			  builder.put("twitterFollowerMin", minTwitterFollower);
		  }

		  if (maxTwitterFollower != 0) {
			  builder.put("twitterFollowerMax", maxTwitterFollower);
		  }

		  if (minTiktokFollower != 0) {
			  builder.put("tiktokFollowerMin", minTiktokFollower);
		  }

		  if (maxTiktokFollower != 0) {
			  builder.put("tiktokFollowerMax", maxTiktokFollower);
		  }

		  if (minYoutubeFollower != 0) {
			  builder.put("youtubeFollowerMin", minYoutubeFollower);
		  }

		  if (maxYoutubeFollower != 0) {
			  builder.put("youtubeFollowerMax", maxYoutubeFollower);
		  }

		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
				  builder.put("tagId" + i, modelSearchParam.getTags().get(i));
			  }
		  }

		  if (!StringUtils.isBlank(modelSearchParam.getKeyword())) {
			  builder.put("keyword", "%" + modelSearchParam.getKeyword() + "%");
		  }

		  builder.put("secretKey", Crypto.SECRET_STRING);

		  if (startLimit > -1 && endLimit > -1){
	          builder.put("startLimit", startLimit);
	          builder.put("endLimit", endLimit);
	      }

	      return builder.build();
	  }

	  /**
	   * 条件検索パラメータ取得
	   * @return
	   */
	  private ImmutableMap<String, Object> getSearchParameterAlliance(
			  ModelSearchParamDto modelSearchParam,
			  Long clientId,
			  int startLimit,
			  int endLimit
	  ) {
		  ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		  int ageMin = Objects.isNull(modelSearchParam.getMinAge()) ? 0 : modelSearchParam.getMinAge();
		  int ageMax = Objects.isNull(modelSearchParam.getMaxAge()) ? 0 : modelSearchParam.getMaxAge();
		  int heightMin = Objects.isNull(modelSearchParam.getMinHeight()) ? 0 : modelSearchParam.getMinHeight();
		  int heightMax = Objects.isNull(modelSearchParam.getMaxHeight()) ? 0 : modelSearchParam.getMaxHeight();
		  int minInstagramFollower = Objects.isNull(modelSearchParam.getMinInstagramFollower()) ? 0 : modelSearchParam.getMinInstagramFollower();
		  int maxInstagramFollower = Objects.isNull(modelSearchParam.getMaxInstagramFollower()) ? 0 : modelSearchParam.getMaxInstagramFollower();
		  int minTwitterFollower = Objects.isNull(modelSearchParam.getMinTwitterFollower()) ? 0 : modelSearchParam.getMinTwitterFollower();
		  int maxTwitterFollower = Objects.isNull(modelSearchParam.getMaxTwitterFollower()) ? 0 : modelSearchParam.getMaxTwitterFollower();
		  int minTiktokFollower = Objects.isNull(modelSearchParam.getMinTiktokFollower()) ? 0 : modelSearchParam.getMinTiktokFollower();
		  int maxTiktokFollower = Objects.isNull(modelSearchParam.getMaxTiktokFollower()) ? 0 : modelSearchParam.getMaxTiktokFollower();
		  int minYoutubeFollower = Objects.isNull(modelSearchParam.getMinYoutubeFollower()) ? 0 : modelSearchParam.getMinYoutubeFollower();
		  int maxYoutubeFollower = Objects.isNull(modelSearchParam.getMaxYoutubeFollower()) ? 0 : modelSearchParam.getMaxYoutubeFollower();

		  if (heightMin != 0) {
			  builder.put("heightMin", heightMin);
		  }

		  if (heightMax != 0) {
			  builder.put("heightMax", heightMax);
		  }

		  if (ageMin != 0) {
			  builder.put("ageMin", ageMin);
		  }

		  if (ageMax != 0) {
			  builder.put("ageMax", ageMax);
		  }

		  if (minInstagramFollower != 0) {
			  builder.put("instagramFollowerMin", minInstagramFollower);
		  }

		  if (maxInstagramFollower != 0) {
			  builder.put("instagramFollowerMax", maxInstagramFollower);
		  }

		  if (minTwitterFollower != 0) {
			  builder.put("twitterFollowerMin", minTwitterFollower);
		  }

		  if (maxTwitterFollower != 0) {
			  builder.put("twitterFollowerMax", maxTwitterFollower);
		  }

		  if (minTiktokFollower != 0) {
			  builder.put("tiktokFollowerMin", minTiktokFollower);
		  }

		  if (maxTiktokFollower != 0) {
			  builder.put("tiktokFollowerMax", maxTiktokFollower);
		  }

		  if (minYoutubeFollower != 0) {
			  builder.put("youtubeFollowerMin", minYoutubeFollower);
		  }

		  if (maxYoutubeFollower != 0) {
			  builder.put("youtubeFollowerMax", maxYoutubeFollower);
		  }

		  if (clientId != 0) {
			  builder.put("clientId", clientId);
		  }

		  if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
			  for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
				  builder.put("tagId" + i, modelSearchParam.getTags().get(i));
			  }
		  }

		  if (startLimit > -1 && endLimit > -1) {
			  builder.put("startLimit", startLimit);
			  builder.put("endLimit", endLimit);
		  }

		  if (!StringUtils.isBlank(modelSearchParam.getKeyword())) {
			  builder.put("keyword", "%" + modelSearchParam.getKeyword() + "%");
		  }

		  builder.put("secretKey", Crypto.SECRET_STRING);

		  return builder.build();
	  }
}
