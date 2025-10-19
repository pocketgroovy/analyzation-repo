package jp.cloudcasting.bijin.common.repository.impl;

import java.util.List;
import java.util.function.BiFunction;

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.ModelLike;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.common.repository.ModelLikePagingRepository;

@Repository
public class ModelLikePagingRepositoryImpl extends AbstractPagingRepository<ModelLike> implements ModelLikePagingRepository{

    @Override
    public Page<ModelLike> getSortModelLikeByClientId(long clientId, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return findAll((table, cb) -> cb.equal(table.get("clientId"), clientId), sort, direction, pageable);
    }
    
    @Override
    protected Page<ModelLike> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }

    private CustomJpaRepository<ModelLike, Long> customJpaRepository;

    @Autowired
    public ModelLikePagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepository(
                    ModelLike.class,
                    entityManager,
                    ImmutableMap.of(
                            "client", Client.class,
                            "model", Model.class)
                );
    }
    
}