package jp.cloudcasting.bijin.common.repository.impl;


import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.common.repository.ViolationPagingRepository;
import jp.cloudcasting.bijin.portal.util.PageUtil;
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

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;

@Repository
public class ViolationPagingRepositoryImpl extends AbstractPagingRepository<Report> implements ViolationPagingRepository {

//	private CustomJpaRepository<Report, Long> customJpaRepository;
    private CustomJpaRepository<Report, Long> customJpaJoinReportRepository;

	@Autowired
	public ViolationPagingRepositoryImpl(EntityManager entityManager) {
		customJpaJoinReportRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
				Report.class,
				entityManager,
				new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
						.put("offer", ImmutablePair.of(Offer.class, JoinType.LEFT))
						.put("subscriber", ImmutablePair.of(Subscriber.class, JoinType.LEFT))
						.put("subscriber.job", ImmutablePair.of(Job.class, JoinType.LEFT))
						.put("offer.job", ImmutablePair.of(Job.class, JoinType.LEFT))
						.put("subscriber.model", ImmutablePair.of(Model.class, JoinType.LEFT))
						.put("offer.talent", ImmutablePair.of(Model.class, JoinType.LEFT))
						.put("subscriber.model.user", ImmutablePair.of(User.class, JoinType.LEFT))
						.put("offer.talent.user", ImmutablePair.of(User.class, JoinType.LEFT))
						.put("offer.job.client", ImmutablePair.of(Client.class, JoinType.LEFT))
						.put("subscriber.job.client", ImmutablePair.of(Client.class, JoinType.LEFT))
						.build()
		);
	}

    @Override
    public Page<Report> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaJoinReportRepository.findAll(where, sort, direction, pageable);
    }
    
    @Override
    public Page<Report> findViolantion(final boolean violationDetail, final boolean castName, 
    		final boolean profileCode, final boolean jobToken, final String searchValue, 
    		final String sortColumn, final String sortOrder, final PageRequest pageRequest) {
    	Direction direction=null;
    	List<String> sort = null;
    	if(sortColumn != null && sortOrder != null) {
    		direction = PageUtil.toDirection(sortOrder);
    		switch(sortColumn) {
    		case "created":
    			sort = Collections.singletonList("registerDatetime");
    			break;
    		}
    	} else {
    		direction = PageUtil.toDirection("desc");
    		sort = Collections.singletonList("id");
    	}
    	return customJpaJoinReportRepository.findAll((table,cb) -> {
    		List<Predicate> predicate = new ArrayList<>();
			predicate.add(
				cb.or(
					cb.isNotNull(table.get("subscriber")),
					cb.isNotNull(table.get("offer"))
				)
			);

			predicate.add(cb.isNotNull(table.get("violationType")));

    		if(violationDetail) {
    			predicate.add(cb.like(table.get("violationDetail"), "%" + searchValue + "%"));
    		}
    		if(castName) {
    			predicate.add(
    				cb.or(
						cb.like(table.get("subscriber.model.user.name"), "%" + searchValue + "%"),
    					cb.like(table.get("offer.talent.user.name"), "%" + searchValue + "%")
					)
				);
    		}
    		if(profileCode) {
				System.out.println("profileCode");
    			predicate.add(
					cb.or(
						cb.like(table.get("subscriber.model.profileCode"), "%" + searchValue + "%"),
						cb.like(table.get("offer.talent.profileCode"), "%" + searchValue + "%")
					)
				);
    		}
    		if(jobToken) {
				System.out.println("jobToken");
				predicate.add(
					cb.or(
						cb.equal(table.get("subscriber.job.id"), cb.literal(Long.parseLong(searchValue))),
						cb.equal(table.get("offer.job.id"), cb.literal(Long.parseLong(searchValue)))
					)
				);
    		}
    		return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
    	},sort,direction, pageRequest);
    }
	
	@Override
    public List<Report> getAllViolationList() {
        return customJpaJoinReportRepository.findAll();
    }
}
