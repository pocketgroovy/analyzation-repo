package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.CryptColumns;
import jp.cloudcasting.bijin.common.repository.AgencyPagingRepository;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.portal.dto.AgencyDto;
import jp.cloudcasting.bijin.portal.util.PageUtil;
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
import java.util.Map;
import java.util.function.BiFunction;

@Repository
public class AgencyPagingRepositoryImpl extends AbstractPagingRepository<Agency> implements AgencyPagingRepository {

    private CustomJpaRepository<Agency, Long> customJpaRepository;

    @Autowired
    public AgencyPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Agency.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                        .build()
        );
//        customJpaRepository = CustomJpaRepository.createCustomJpaRepository(
//                Agency.class,
//                entityManager,
//                ImmutableMap.of(
//                      "clients", Client.class,
//                      "models", Model.class)
//                );
    }

    @Override
    public Page<Agency> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }
    
    @Override
    public Page<AgencyDto> getAgencyPage(final String sortColumn
            ,final int pageNumber, final int pageSize, String searchColumn,String searchValue,String order) {
        final Map<String, List<String>> sortColumns = new ImmutableMap.Builder<String, List<String>>()
                .put("agencyName", ImmutableList.of("agencyName"))
                .put("registerDateTime", ImmutableList.of("created"))
//                .put("clientRegisterNum", ImmutableList.of("clients"))
//                .put("castRegisterNum", ImmutableList.of("models"))
                .build();
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        order = order != null ? order : "desc";
        Direction direction = PageUtil.toDirection(order);
        List<String> sort = sortColumn == null ? Collections.singletonList("id") : sortColumns.get(sortColumn);
        return customJpaRepository.findAll((table, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.equal(table.get("deleteFlag"), (byte)0));

            if(searchColumn != null && searchValue != null){
                if(searchColumn.equals("agencyName")){
                    predicate.add(cb.like(table.get("agencyName"), "%" + searchValue + "%"));
                }else if(searchColumn.equals("agencyCode")){
                    predicate.add(cb.like(table.get("agencyCode"), "%" + searchValue + "%"));
                }else if(searchColumn.equals("all")){
                    predicate.add(
                            cb.or(
                                    cb.like(table.get("agencyCode"), "%" + searchValue + "%"),
                                    cb.like(table.get("agencyName"), "%" + searchValue + "%")
                            ));
                }
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        }, sort, direction, pageRequest).map(AgencyDto::new);
    }
}
