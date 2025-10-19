package jp.cloudcasting.bijin.common.repository.impl;


import java.util.List;
import java.util.function.BiFunction;

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.CryptColumns;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;

@Repository
public class SettlementOrderPagingRepositoryImpl extends AbstractPagingRepository<SettlementOrder> {
    private CustomJpaRepository<SettlementOrder, Long> customJpaRepository;

    @Autowired
    public SettlementOrderPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                SettlementOrder.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                  .put("job", ImmutablePair.of(Job.class, JoinType.LEFT))
                  .put("offer", ImmutablePair.of(Offer.class, JoinType.LEFT))
                  .put("offer.userBySubmitterId", ImmutablePair.of(User.class, JoinType.LEFT))
                  .put("job.client", ImmutablePair.of(Client.class, JoinType.LEFT))
                  .put("job.client.user", ImmutablePair.of(User.class, JoinType.LEFT))
                  .build()
        );
    }

    @Override
    public Page<SettlementOrder> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }   
}
