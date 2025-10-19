package jp.cloudcasting.bijin.common.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import jp.cloudcasting.bijin.common.entity.Genretag;

/**
 * ジャンルタグ テーブルリポジトリ
 */
public interface GenretagPagingRepository {
	public Page<Genretag> findGenreTag(final String GenreTag,final String sortColumn,final String sortOrder
			,final PageRequest pageRequest, final Byte negativeFlag, final Byte status, final Long genreTagId);
}
