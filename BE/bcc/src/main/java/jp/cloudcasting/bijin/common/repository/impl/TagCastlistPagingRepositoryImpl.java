package jp.cloudcasting.bijin.common.repository.impl;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Repository;
import org.thymeleaf.util.ListUtils;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.entity.Genretag;
import jp.cloudcasting.bijin.common.entity.TagCastlist;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.common.repository.TagCastlistPagingRepository;
import jp.cloudcasting.bijin.portal.util.PageUtil;


@Repository
public class TagCastlistPagingRepositoryImpl extends AbstractPagingRepository<TagCastlist> implements TagCastlistPagingRepository {

    private CustomJpaRepository<TagCastlist, Long> customJpaRepository;

    @Autowired
    public TagCastlistPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepository(
                TagCastlist.class,
                entityManager,
                ImmutableMap.of(
                        "genretag", Genretag.class)
        );
    }

    @Override
    public Page<TagCastlist> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }

    @Override
    public Page<TagCastlist> findTagCastlist(
            final String searchValue,
            final boolean searchUrlCode,
            final boolean searchCastlistName,
            final boolean searchGenreTagName,
            final boolean searchTagId,
            final String sortColumn,final String sortOrder,final PageRequest pageRequest) {
        Direction direction=null;
        List<String> sort = null;
        if(sortColumn != null && sortOrder != null) {
            direction = PageUtil.toDirection(sortOrder);
            switch(sortColumn) {
                case "name":
                    sort = Collections.singletonList("name");
                    break;
                case "postingStartDate":
                    sort = Collections.singletonList("postingStartDate");
                    break;
                case "createdAt":
                    sort = Collections.singletonList("createdAt");
                    break;
            }
        } else {
            direction = PageUtil.toDirection("desc");
            sort = Collections.singletonList("id");
        }
        return customJpaRepository.findAll((table,cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.equal(table.get("deleteFlag"), 0));
            if (searchUrlCode && searchValue!=null) {
                predicate.add(cb.like(table.get("urlCode"), "%" + searchValue + "%"));
            }
            if (searchCastlistName && searchValue!=null) {
                predicate.add(cb.like(table.get("name"), "%" + searchValue + "%"));
            }
            if (searchGenreTagName && searchValue!=null) {
                predicate.add(cb.like(table.get("genretag.name"), "%" + searchValue + "%"));
            }
            if (searchTagId && searchValue != null) {
                Long tagId = searchValue.matches("\\d+") ? Long.parseLong(searchValue) : -1L;
                predicate.add(cb.equal(table.get("genretag.id"), tagId));
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        },sort,direction, pageRequest);
    }

}
