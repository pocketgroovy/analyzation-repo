package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.entity.OfferItem;
import jp.cloudcasting.bijin.common.repository.SearchCastRecommendJobsRepository;
import jp.cloudcasting.bijin.portal.dto.JobsForModelDto;
import jp.cloudcasting.bijin.portal.dto.OfferItemDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.TaxUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * SearchCastRecommendJobsRepositoryImpl created by suginohara
 */
@Repository
public class SearchCastRecommendJobsRepositoryImpl implements SearchCastRecommendJobsRepository {

	// hblab add ,oi.audition_flag,oi.audition_external_link_flag 25/02/2021
	private static final String SQL_SELECT_BASE = "SELECT DISTINCT j.*,oi.audition_flag,oi.audition_external_link_flag FROM job j ";

	private static final String SQL_WHERE_BASE = "WHERE j.job_type = 0 AND j.recruitment_start_datetime < NOW() AND j.recruitment_end_datetime > NOW() AND j.approval_status = 2 ";

	private static final String SQL_WHERE_JOB_NOT_PUBLIC_BY_TAG = " AND j.id not in (select distinct jnpbt2.job_id\n" +
																"                           from job_not_public_by_tag jnpbt2\n" +
																"                           where jnpbt2.tag_id in (select distinct t.tag_id\n" +
																"                                                   from user_genre_tag t \n" +
																"                                                   where t.user_id = :userId and t.status = 1)) ";

    private static final String SQL_OFFER_ITEM_BASE = "SELECT oi.* FROM offer_item oi WHERE oi.job_id = :jobId ";

	private static final String SQL_JOIN_AGENCYCODE_BASE = "INNER JOIN user u ON j.client_id = u.id INNER JOIN client c ON u.id = c.user_id LEFT JOIN agency a ON u.id = a.user_id LEFT JOIN enterprise_jobs_tags ejt ON j.id = ejt.job_id LEFT JOIN enterprise_tags et ON ejt.tag_id = et.id LEFT JOIN enterprise_models_tags emt ON et.id = emt.tag_id ";

	private static final String SQL_JOIN_NOT_AGENCYCODE_BASE = "INNER JOIN user u ON j.client_id = u.id ";

	private static final String SQL_JOIN_ALLIANCE_TAG = " LEFT OUTER JOIN alliance_genre_tag agt ON u.alliance_id = agt.alliance_id LEFT OUTER JOIN (SELECT tag_id FROM user_genre_tag ugt INNER JOIN model m ON m.user_id = ugt.user_id WHERE m.profile_code = :profileCode AND ugt.status = 1 ) ut ON ut.tag_id = agt.tag_id ";

	// hblab add 25/02/2021
	private static final String SQL_JOIN_OFFER_ITEM = " INNER JOIN offer_item oi ON oi.job_id = j.id ";

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public List<JobsForModelDto> getCastRecommendJobs(String profileCode, String agencyCode, List<Integer> offerTypeList, List<Integer> prefectureId, int listSize,
													  Byte gender, Long age, Long organizerId, Long userId) {
		List<JobsForModelDto> list = jdbcTemplate.query(
				createJobSearchSql(profileCode, agencyCode, offerTypeList, prefectureId, gender, organizerId),
				getJobSearchParameter(profileCode, agencyCode, prefectureId, userId),
				(rs, rowNum) -> {
					return new JobsForModelDto(
							BigIntObfuscator.obfuscateForJobId(rs.getLong("id"), rs.getByte("job_type")),
							rs.getLong("version"),
							rs.getString("job_token"),
							rs.getString("job_name"),
							rs.getByte("job_type"),
							rs.getString("job_details"),
							rs.getString("url"),
							rs.getByte("approval_status"),
							rs.getString("approval_notes"),
							rs.getLong("client_id"),
							rs.getString("client_name"),
							rs.getString("client_details"),
							rs.getShort("applicant_count"),
							rs.getDate("recruitment_start_datetime"),
							rs.getTimestamp("recruitment_end_datetime"),
							rs.getString("main_img"),
							rs.getString("job_catch_copy"),
							rs.getTimestamp("work_start_datetime"),
							rs.getTimestamp("work_end_datetime"),
							rs.getTimestamp("work_meeting_datetime"),
							rs.getString("work_details"),
							rs.getString("work_place"),
							rs.getString("work_address"),
							rs.getString("work_prefecture_id"),
							rs.getInt("transportation_fee"),
							rs.getByte("transportation_fee_type"),
							rs.getInt("appearance_fee"),
							rs.getByte("recruitment_age_min"),
							rs.getByte("recruitment_age_max"),
							rs.getString("recruitment_notes"),
							rs.getShort("pass_level"),
							rs.getString("notes"),
							rs.getString("selection_method"),
							rs.getTimestamp("selection_announcement"),
							rs.getString("img1"),
							rs.getString("img1_caption"),
							rs.getString("img2"),
							rs.getString("img2_caption"),
							rs.getString("img3"),
							rs.getString("img3_caption"),
							rs.getString("free_question1"),
							rs.getString("free_question2"),
							rs.getString("free_question3"),
							rs.getString("free_question4"),
							rs.getString("free_question5"),
							rs.getString("picture1_caption"),
							rs.getString("picture2_caption"),
							rs.getString("notes2"),
							false,
							(byte)0,
							rs.getTimestamp("register_datetime"),
							getOfferItem(rs.getLong("id")),
							(byte)0,
							null,
							null,
							rs.getByte("open_flag"),
							rs.getString("genre"),
							rs.getString("main"),
							rs.getInt("offer_type"),
							rs.getByte("weather_condition"),
							rs.getString("in_bad_condition"),
							rs.getString("client_preparation"),
							rs.getString("client_preparation_detail"),
							rs.getByte("cast_preparation"),
							rs.getString("cast_preparation_detail"),
							rs.getByte("gender"),
							rs.getString("movie_caption"),
							// hblab add 25/02/2021
							rs.getByte("audition_flag"),
							rs.getByte("audition_external_link_flag"),
							// end hblab add 25/02.2021
							rs.getByte("sns_check_option_before_posting"),
							rs.getByte("sns_report")
							);
		});

		// おすすめ案件のソート処理
		List<JobsForModelDto> sortList = new ArrayList<JobsForModelDto>();
		List<JobsForModelDto> remainingList = new ArrayList<JobsForModelDto>();
		if (list.size() > 0) {
			int count = 0;

			for (JobsForModelDto dto : list) {
				Byte ageMin = dto.getRecruitmentAgeMin()==null ? 0 : dto.getRecruitmentAgeMin();
				Byte ageMax = dto.getRecruitmentAgeMax()==null ? 0 : dto.getRecruitmentAgeMax();
				// １．「キャストの年齢がマッチ」
				if (count < listSize &&
					(age == null ||
						(ageMin>0 && ageMax>0 && ageMin<=age && ageMax>=age) ||
						(ageMin>0 && ageMax==0 && ageMin<=age) || (ageMin==0 && ageMax>0 && ageMax>=age))) {
					count++;
					sortList.add(dto);
				} else {
					remainingList.add(dto);
				}
			}
			// 要求リスト数に満たない場合
			List<JobsForModelDto> remainingList2 = new ArrayList<JobsForModelDto>();
			if (count < listSize && remainingList.size() > 0) {
				for (JobsForModelDto dto : remainingList) {
					// ２．「キャストの性別が一致」
					if (count < listSize &&
							dto.getGender() == gender) {
						count++;
						sortList.add(dto);
					} else {
						remainingList2.add(dto);
					}
				}
			}
			// 要求リスト数に満たない場合
			List<JobsForModelDto> remainingList3 = new ArrayList<JobsForModelDto>();
			if (count < listSize && remainingList2.size() > 0) {
				for (JobsForModelDto dto : remainingList2) {
					// ３．「お仕事希望エリアとオファーエリアがマッチ」
					boolean isMatch = false;
					for (int i = 0; i < prefectureId.size(); i++) {
						if (count < listSize && !isMatch &&
								(prefectureId.get(i) - 1) == dto.getWorkPrefectureId().indexOf(1, prefectureId.get(i))) {
							count++;
							isMatch = true;
							sortList.add(dto);
						}
					}
					if (!isMatch) {
						remainingList3.add(dto);
					}
				}
			}
			List<JobsForModelDto> remainingList4 = new ArrayList<JobsForModelDto>();
			if (count < listSize && remainingList3.size() > 0) {
				for (JobsForModelDto dto : remainingList3) {
					// ４．「オファージャンルとキャストジャンルがマッチ」かつ「お仕事希望エリアとオファーエリアがマッチ」
					boolean isMatch = false;
					for (Integer offerType : offerTypeList) {
						for (int i = 0; i < prefectureId.size(); i++) {
							if (count < listSize && !isMatch &&
									dto.getOfferType() == offerType && (prefectureId.get(i) - 1) == dto.getWorkPrefectureId().indexOf(1, prefectureId.get(i))) {
								count++;
								isMatch = true;
								sortList.add(dto);
							}
						}
					}
					if (!isMatch) {
						remainingList4.add(dto);
					}
				}
			}
			// 要求リスト数に満たない場合
			if (count < listSize && remainingList4.size() > 0) {
				for (JobsForModelDto dto : remainingList4) {
					// ５．「オファージャンルとキャストジャンルがマッチ」
					for (Integer offerType : offerTypeList) {
						if (count < listSize && dto.getOfferType() == offerType) {
							count++;
							sortList.add(dto);
						}
					}
				}
			}
		}

		return sortList;
	}

	private String createJobSearchSql(String profileCode, String agencyCode, List<Integer> offerTypeList, List<Integer> prefectureId, Byte gender, Long organizerId) {
		String sql = SQL_SELECT_BASE;

		if (agencyCode != null && !"".equals(agencyCode)) {
			sql += SQL_JOIN_AGENCYCODE_BASE;
		} else {
			sql += SQL_JOIN_NOT_AGENCYCODE_BASE;
		}

		sql += SQL_JOIN_ALLIANCE_TAG;

		// hblab add 25/02/2021
		sql += SQL_JOIN_OFFER_ITEM;
		// end hblab add 25/02/2021
		sql += SQL_WHERE_BASE;

		sql += SQL_WHERE_JOB_NOT_PUBLIC_BY_TAG;

		// 性別登録されている場合は性別以外を対象としない
		if (gender != null) {
			sql += "AND IFNULL(j.gender, 0) in (0, " + gender + ", 3) ";
		}

		if (profileCode != null) {
			sql += "AND NOT EXISTS (SELECT * FROM subscriber WHERE profile_code LIKE :profileCode AND job_id = j.id) ";
		}

		if (agencyCode != null && !"".equals(agencyCode)) {
			//agencyCodeありの場合
			if(organizerId != 0){
				sql += "AND ((j.set_limit = 0 AND ((ejt.tag_id IS NULL AND (u.type_id = 1 OR c.agency_code = :notLikeAgencyCode OR a.code = :notLikeAgencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) OR (j.set_limit = 2 AND j.show_agencies LIKE :agencyCode )) ";
			}else{
				sql += "AND (((j.set_limit = 0 OR j.set_limit = 1 ) AND ((ejt.tag_id IS NULL AND (u.type_id = 1 OR c.agency_code = :notLikeAgencyCode OR a.code = :notLikeAgencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) OR (j.set_limit = 2 AND j.show_agencies LIKE :agencyCode )) ";
			}
		} else {
			//agencyCodeなしの場合
			sql += "AND ((j.set_limit = 0 AND u.type_id = 1) OR j.set_limit = 1) ";
		}

		// キャストジャンルとお仕事希望都道府県の和集合を取得
		if (offerTypeList != null && offerTypeList.size() > 0) {
			sql += "AND (";
			if (prefectureId != null && prefectureId.size() > 0) {
				sql += " (";
			}
			for (int i = 0; i < offerTypeList.size(); i++) {
				if (i == (offerTypeList.size() - 1)) {
					sql += "j.offer_type = " + offerTypeList.get(i) + " ";
				} else {
					sql += "j.offer_type = " + offerTypeList.get(i) + " OR ";
				}
			}
			sql += ") ";
		}

		if (prefectureId != null && prefectureId.size() > 0) {
			if (offerTypeList != null && offerTypeList.size() > 0) {
				sql += "OR (";
			} else {
				sql += "AND (";
			}
			for(int i = 0;i < prefectureId.size();i++){
				if(i == (prefectureId.size() - 1)){
					sql += ":prefectureId" + i + " = locate('1', j.work_prefecture_id, :prefectureId" + i + ") ";
				}else{
					sql += ":prefectureId" + i + " = locate('1', j.work_prefecture_id, :prefectureId" + i + ") OR ";
				}
			}
			sql += ") ";
			if (offerTypeList != null && offerTypeList.size() > 0) {
				sql += ") ";
			}
		}

		//アライアンスタグ
		sql += " AND (u.alliance_id IS NULL OR (u.alliance_id IS NOT NULL AND agt.tag_id IS NOT NULL AND ut.tag_id IS NOT NULL)) ";
		
		sql += "GROUP BY j.id ";
		sql += "ORDER BY j.recruitment_start_datetime DESC ";

		return sql;
	}

	private ImmutableMap<String, Object> getJobSearchParameter(String profileCode, String agencyCode, List<Integer> prefectureId, Long userId) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		if (profileCode != null) {
			builder.put("profileCode", profileCode);
		}

		if (agencyCode != null && !"".equals(agencyCode)) {
			builder.put("agencyCode", "%" + agencyCode + "%");
		}

		if (agencyCode != null && !"".equals(agencyCode)) {
			builder.put("notLikeAgencyCode", agencyCode);
		}

		if (prefectureId != null && prefectureId.size() > 0) {
			for(int i = 0;i < prefectureId.size();i++){
				builder.put("prefectureId" + i, prefectureId.get(i));
			}
		}

		if (userId != null) {
			builder.put("userId", userId);
		}

		return builder.build();
	}

	//契約に関する詳細のデータ取得
	public OfferItemDto getOfferItem(final long jobId){
		try{
			OfferItem offerItem = jdbcTemplate.queryForObject(
					SQL_OFFER_ITEM_BASE,
					new MapSqlParameterSource().addValue("jobId", jobId),
					new BeanPropertyRowMapper<OfferItem>(OfferItem.class));
			return new OfferItemDto(offerItem);
		}catch (EmptyResultDataAccessException ex){
			return null;
		}
	}
}
