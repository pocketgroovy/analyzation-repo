package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Genre;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;

/**
 * genre テーブルリポジトリ
 */
public interface GenreRepository extends JpaRepository<Genre, Long>, JpaSpecificationExecutor<Genre> {
	
	/* 全てのジャンルを取得(orderの昇順) */
	List<Genre> findAllByOrderByOrderAsc();
	
	/* 指定ID（複数）のジャンルを取得(orderの昇順) */
	List<Genre> findByIdInOrderByOrderAsc(List<Long> ids);
}
