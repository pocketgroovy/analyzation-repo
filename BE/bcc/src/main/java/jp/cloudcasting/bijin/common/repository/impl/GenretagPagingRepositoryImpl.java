package jp.cloudcasting.bijin.common.repository.impl;


import jp.cloudcasting.bijin.common.entity.Genretag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Repository;
import org.thymeleaf.util.ListUtils;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.repository.GenretagPagingRepository;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.portal.util.PageUtil;

@Repository
public class GenretagPagingRepositoryImpl extends AbstractPagingRepository<Genretag> implements GenretagPagingRepository {

    private CustomJpaRepository<Genretag, Long> customJpaRepository;

    @Autowired
    public GenretagPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepository(
        	Genretag.class,
			entityManager,
			ImmutableMap.of());
    }

    @Override
    public Page<Genretag> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }

	@Override
	public Page<Genretag> findGenreTag(final String genreTag,final String sortColumn,final String sortOrder
			,final PageRequest pageRequest, final Byte negativeFlag, final Byte status, final Long genreTagId) {
		Direction direction=null;
		List<String> sort = null;
		if(sortColumn != null && sortOrder != null) {
			direction = PageUtil.toDirection(sortOrder);
			switch(sortColumn) {
			case "tag":
				sort = Collections.singletonList("name");
				break;
			case "regdate":
				sort = Collections.singletonList("regdate");
				break;
			}
		} else {
			direction = PageUtil.toDirection("desc");
			sort = Collections.singletonList("regdate");
		}
		return customJpaRepository.findAll((table,cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			if(negativeFlag != null){
				if(negativeFlag == (byte) 0 || negativeFlag == (byte) 1 ){
					predicate.add(cb.equal(table.get("negativeFlag"), negativeFlag));
				}else{
					predicate.add(cb.isNull(table.get("negativeFlag")));
				}
			}
			if(status != null){
				predicate.add(cb.equal(table.get("status"), status));
			}
			if (!StringUtils.isBlank(genreTag) && Objects.nonNull(genreTagId)) {
				if (genreTagId == 0) {
					predicate.add(cb.like(table.get("name"), "%" + genreTag + "%"));
				} else {
					predicate.add(cb.or(
							cb.like(table.get("id").as(String.class), "%" + genreTagId + "%"),
							cb.like(table.get("name"), "%" + genreTag + "%"))
					);
				}
			}
			if (!StringUtils.isBlank(genreTag) && Objects.isNull(genreTagId)) {
				predicate.add(cb.or(
						cb.like(table.get("name"), "%" + genreTag + "%"))
				);
			}
			if (Objects.nonNull(genreTagId) && StringUtils.isBlank(genreTag)) {
				if (genreTagId == 0) {
					predicate.add(cb.or(
							cb.equal(table.get("id"), 0))
					);
				} else {
					predicate.add(cb.or(
							cb.like(table.get("id").as(String.class), "%" + genreTagId + "%"))
					);
				}
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		},sort,direction, pageRequest);
	}
}
