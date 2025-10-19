package jp.cloudcasting.bijin.common.repository.impl;


import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.ClientUseCount;
import jp.cloudcasting.bijin.common.entity.CryptColumns;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.repository.ClientPagingRepository;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.portal.Constants.Common;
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

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;

@Repository
public class ClientPagingRepositoryImpl extends AbstractPagingRepository<Client> implements ClientPagingRepository {

    private CustomJpaRepository<Client, Long> customJpaRepository;
    private CustomJpaRepository<Client, Long> customJpaJoinReportRepository;
    private CustomJpaRepository<Client, Long> customJpaJoinModelRepository;

    @Autowired
    public ClientPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepository(
			Client.class,
			entityManager,
			ImmutableMap.of(
				"clientUseCount", ClientUseCount.class,
				"agency", Agency.class,
				"user",User.class)
			);
        customJpaJoinReportRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
    		Client.class,
            entityManager,
            new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                    .put("user", ImmutablePair.of(User.class, JoinType.INNER))
                    .put("agency", ImmutablePair.of(Agency.class, JoinType.LEFT))
                    .put("clientUseCount", ImmutablePair.of(ClientUseCount.class, JoinType.LEFT))
                    .build()
        );
        customJpaJoinModelRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Client.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                        .put("user", ImmutablePair.of(User.class, JoinType.INNER))
                        .build()
        );
    }

    @Override
    public Page<Client> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }

	@Override
	public Page<Client> findClientFromAgency(final long agentId,final String companyName,final String kanaCompanyName
			,final String sortColumn,final String sortOrder, final PageRequest pageRequest) {
		Direction direction=null;
		List<String> sort = null;
		if(sortColumn != null && sortOrder != null) {
			direction = PageUtil.toDirection(sortOrder);
			switch(sortColumn) {
			case "name":
				sort = Collections.singletonList("user.name");
				break;
			case "created":
				sort = Collections.singletonList("user.created");
				break;
			case "lastlogin":
				sort = Collections.singletonList("user.lastLogin");
				break;
			case "recruitmentCount":
				sort = Collections.singletonList("clientUseCount.recruitmentCount");
				break;
			case "recruitmentEstablishmentCount":
				sort = Collections.singletonList("clientUseCount.recruitmentEstablishmentCount");
				break;
			case "designationCount":
				sort = Collections.singletonList("clientUseCount.designationCount");
				break;
			case "designationEstablishmentCount":
				sort = Collections.singletonList("clientUseCount.designationEstablishmentCount");
				break;
			}
		} else {
			direction = PageUtil.toDirection("desc");
			sort = Collections.singletonList("userId");
		}
		return customJpaJoinReportRepository.findAll((table,cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			predicate.add(cb.equal(table.get("agency.id"), agentId));
			if(companyName!=null) {
				predicate.add(cb.like(table.get("user.name"), "%" + companyName + "%"));
			}
			if(kanaCompanyName!=null) {
				predicate.add(cb.like(table.get("user.kana"), "%" + kanaCompanyName + "%"));
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		},sort,direction, pageRequest);
	}

	@Override
	public Page<Client> findClient(final boolean clientId, final boolean mailAddress, final boolean companyName, final boolean kanaCompanyName, final boolean companyAddress,
			final boolean agentCode, final String searchValue, final String sortColumn, final String sortOrder, final PageRequest pageRequest) {
		Direction direction=null;
		List<String> sort = null;

		String tmpClientId = null;
		if(clientId && searchValue != null) {
			try {
				Long.parseLong(searchValue);
				tmpClientId = searchValue;
			} catch (NumberFormatException e) {
				tmpClientId = null;
			}
		}
		final String compareClientId = tmpClientId;

		if(sortColumn != null && sortOrder != null) {
			direction = PageUtil.toDirection(sortOrder);
			switch(sortColumn) {
			case "name":
				sort = Collections.singletonList("user.name");
				break;
			case "created":
				sort = Collections.singletonList("user.created");
				break;
			case "lastlogin":
				sort = Collections.singletonList("user.lastLogin");
				break;
			}
		} else {
			direction = PageUtil.toDirection("desc");
			sort = Collections.singletonList("userId");
		}

		return customJpaJoinReportRepository.findAll((table, cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			predicate.add(
					cb.or(
							cb.equal(table.get("user.typeId"), Common.AccountType.CLIENT_ACCOUNT_ID),
							cb.equal(table.get("user.typeId"), Common.AccountType.ORGANIZER_ACCOUNT_ID),
							cb.equal(table.get("user.typeId"), Common.AccountType.AGENCY_ACCOUNT_ID)
					)
			);
			predicate.add(
					cb.or(
							cb.equal(table.get("user.userStatus"), cb.literal((byte)0)),
							cb.equal(table.get("user.userStatus"), cb.literal((byte)1))
					));
			if(compareClientId!=null) {
				predicate.add(cb.equal(table.get("user.id"), compareClientId));
			}
			if(mailAddress) {
				predicate.add(cb.equal(table.get("user.email"), searchValue));
			}
			if(companyName) {
				predicate.add(cb.like(table.get("user.name"), "%" + searchValue + "%"));
			}
			if(kanaCompanyName) {
				predicate.add(cb.like(table.get("user.kana"), "%" + searchValue + "%"));
			}
			if(companyAddress) {
				predicate.add(cb.like(table.get("address1"), "%" + searchValue + "%"));
			}
			if(agentCode) {
				predicate.add(cb.like(table.get("agency.agencyCode"), "%" + searchValue + "%"));
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		},sort,direction, pageRequest);
	}

	@Override
	public Page<Client> findOrganizer(final String organizerName,final String agentCode
			,final String sortColumn,final String order,final PageRequest pageRequest) {
		Direction direction=null;
		List<String> sort = null;
		if(sortColumn != null && order != null) {
			direction = PageUtil.toDirection(order);
			switch(sortColumn) {
			case "name":
				sort = Collections.singletonList("user.name");
				break;
			case "regdate":
				sort = Collections.singletonList("user.created");
				break;
			/* case "castcount":
				sort = Collections.singletonList("userId");
				break; */
			}
		} else {
			direction = PageUtil.toDirection("desc");
			sort = Collections.singletonList("userId");
		}
		return customJpaJoinModelRepository.findAll((table,cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			predicate.add(cb.equal(table.get("user.typeId"), Common.AccountType.ORGANIZER_ACCOUNT_ID));
			predicate.add(cb.equal(table.get("user.userStatus"), 1));
			if(organizerName!=null) {
				predicate.add(cb.like(table.get("user.name"), "%" + organizerName + "%"));
			}
			if(agentCode!=null) {
				predicate.add(cb.like(table.get("agencyCode"), "%" + agentCode + "%"));
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		},sort,direction, pageRequest);
	}
}
