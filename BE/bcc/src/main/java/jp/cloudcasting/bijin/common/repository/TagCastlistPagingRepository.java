package jp.cloudcasting.bijin.common.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import jp.cloudcasting.bijin.common.entity.TagCastlist;

/**
 * Tag_Castlist テーブルリポジトリ
 */
public interface TagCastlistPagingRepository {

    public Page<TagCastlist> findTagCastlist(
            final String searchValue,
            final boolean searchUrlCode,
            final boolean searchCastlistName,
            final boolean searchGenreTagName,
            final boolean searchTagId,
            final String sortColumn,final String sortOrder,final PageRequest pageRequest);
}
