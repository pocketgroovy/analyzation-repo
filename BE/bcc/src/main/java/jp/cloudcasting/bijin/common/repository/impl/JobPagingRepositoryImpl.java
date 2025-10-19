package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.common.repository.JobPagingRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.portal.dto.agent.ClientJobDto;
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
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import java.util.*;
import java.util.function.BiFunction;

@Repository
public class JobPagingRepositoryImpl extends AbstractPagingRepository<Job> implements JobPagingRepository{

	@Override
    public Page<Job> getPageStatus(byte status, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return findAll((table, cb) -> cb.equal(table.get("approvalStatus"), status), sort, direction, pageable);
    }

    @Override
    protected Page<Job> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable){
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }

    @Override
    public Page<JobDto> getJobPageByAgency(final User organizer,final Agency agency, final int pageNumber, final int pageSize, final Byte requestNum, final String sortColumn, String order, final String searchValue, final String searchColumn, final Byte jobType,List<Long> jobIds){
        final Map<String, List<String>> sortColumns = new ImmutableMap.Builder<String, List<String>>()
                .put("id", ImmutableList.of("id"))
                .put("registerDatetime", ImmutableList.of("registerDatetime"))
                .put("recruitmentEndDatetime", ImmutableList.of("recruitmentEndDatetime"))
                .put("workStartDatetime", ImmutableList.of("workStartDatetime"))
                .put("clientName", ImmutableList.of("clientName"))
                .build();
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        order = order != null ? order : "desc";
        Direction direction = PageUtil.toDirection(order);
        List<String> sort = sortColumn == null ? Collections.singletonList("id") : sortColumns.get(sortColumn);
        Date now = new Date();
        return customJpaRepository.findAll((root, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.greaterThanOrEqualTo(root.get("approvalStatus"), (Expression) cb.literal(1)));

            if(jobIds == null){
                predicate.add(cb.equal(root.get("client.agency.id"), agency.getId()));
            }
            if (requestNum != null) {
                if (requestNum == (byte) 1 || requestNum == (byte) 0) {
                    predicate.add(
                            cb.equal(root.get("approvalStatus"), requestNum)
                    );
                } else if (requestNum == (byte) 2) {
                    predicate.add(
                            cb.and(
                                    cb.equal(root.get("approvalStatus"), Constants.Job.ApprovalStatus.APPROVEL),
                                    cb.greaterThanOrEqualTo(root.get("recruitmentStartDatetime"), (Expression) cb.literal(now))
                            )
                    );
                } else if (requestNum == (byte) 3) {
                    predicate.add(
                            cb.and(
                                    cb.equal(root.get("approvalStatus"), Constants.Job.ApprovalStatus.APPROVEL),
                                    cb.lessThanOrEqualTo(root.get("recruitmentStartDatetime"), (Expression) cb.literal(now)),
                                    cb.greaterThanOrEqualTo(root.get("recruitmentEndDatetime"), (Expression) cb.literal(now))
                            )
                    );
                } else if (requestNum == (byte) 4) {
                    predicate.add(
                            cb.and(
                                    cb.equal(root.get("approvalStatus"), Constants.Job.ApprovalStatus.APPROVEL),
                                    cb.lessThanOrEqualTo(root.get("recruitmentEndDatetime"), (Expression) cb.literal(now))
                            )
                    );
                } else if (requestNum == (byte) 5) {
                    predicate.add(
                            cb.equal(root.get("approvalStatus"), cb.literal(Constants.Job.ApprovalStatus.DENIAL))
                    );
                } else if (requestNum == (byte) 6) {
                    predicate.add(
                            cb.equal(root.get("approvalStatus"), cb.literal(Constants.Job.ApprovalStatus.BLOCK))
                    );
                }
            }
            if (jobType != null) {
                predicate.add(cb.equal(root.get("jobType"), jobType));
            }
            if(searchColumn != null && searchValue != null){
                if (searchColumn.equals("all")) {
                    predicate.add(cb.like(root.get("clientName"), "%" + searchValue + "%"));
                    predicate.add(cb.like(root.get("jobName"), "%" + searchValue + "%"));
                }else {
                    predicate.add(cb.like(root.get(searchColumn), "%" + searchValue + "%"));
                }
            }
            if(jobIds != null && jobIds.size() != 0){
                predicate.add(root.get("id").in(jobIds));
            }else if(jobIds != null && jobIds.size() == 0){
                predicate.add(root.get("id").in(0));
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        }, sort, direction, pageRequest).map(JobDto::new);
    }

    private CustomJpaRepository<Job, Long> customJpaRepository;

    @Autowired
    public JobPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Job.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                .put("client", ImmutablePair.of(Client.class, JoinType.INNER))
                .put("client.user", ImmutablePair.of(User.class, JoinType.INNER))
                .put("client.agency", ImmutablePair.of(Agency.class, JoinType.LEFT))
                .build()
                );
    }

	@Override
	public Page<ClientJobDto> getClientJobPageByAgency(final Agency agency, final int pageNumber, final int pageSize, final Byte requestNum, final String sortColumn, String order, final String searchValue, final String searchColumn, final Byte jobType,List<Long> jobIds){
        final Map<String, List<String>> sortColumns = new ImmutableMap.Builder<String, List<String>>()
                .put("id", ImmutableList.of("id"))
                .put("jobName", ImmutableList.of("jobName"))
                .put("registerDatetime", ImmutableList.of("registerDatetime"))
                .put("recruitmentStartDatetime", ImmutableList.of("recruitmentStartDatetime"))
                .put("recruitmentEndDatetime", ImmutableList.of("recruitmentEndDatetime"))
                .put("workEndDatetime", ImmutableList.of("workEndDatetime"))
                .put("clientName", ImmutableList.of("clientName"))
                .build();
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        order = order != null ? order : "desc";
        Direction direction = PageUtil.toDirection(order);
        List<String> sort = sortColumn == null ? Collections.singletonList("id") : sortColumns.get(sortColumn);
        Date now = new Date();
        return customJpaRepository.findAll((root, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.greaterThanOrEqualTo(root.get("approvalStatus"), (Expression) cb.literal(1)));

            if(jobIds == null){
                predicate.add(cb.equal(root.get("client.agency.id"), agency.getId()));
            }
            if (requestNum != null) {
                if (requestNum == (byte) 1 || requestNum == (byte) 0) {
                    predicate.add(
                            cb.equal(root.get("approvalStatus"), requestNum)
                    );
                } else if (requestNum == (byte) 2) {
                    predicate.add(
                            cb.and(
                                    cb.equal(root.get("approvalStatus"), Constants.Job.ApprovalStatus.APPROVEL),
                                    cb.greaterThanOrEqualTo(root.get("recruitmentStartDatetime"), (Expression) cb.literal(now))
                            )
                    );
                } else if (requestNum == (byte) 3) {
                    predicate.add(
                            cb.and(
                                    cb.equal(root.get("approvalStatus"), Constants.Job.ApprovalStatus.APPROVEL),
                                    cb.lessThanOrEqualTo(root.get("recruitmentStartDatetime"), (Expression) cb.literal(now)),
                                    cb.greaterThanOrEqualTo(root.get("recruitmentEndDatetime"), (Expression) cb.literal(now))
                            )
                    );
                } else if (requestNum == (byte) 4) {
                    predicate.add(
                            cb.and(
                                    cb.equal(root.get("approvalStatus"), Constants.Job.ApprovalStatus.APPROVEL),
                                    cb.lessThanOrEqualTo(root.get("recruitmentEndDatetime"), (Expression) cb.literal(now))
                            )
                    );
                } else if (requestNum == (byte) 5) {
                    predicate.add(
                            cb.equal(root.get("approvalStatus"), cb.literal(Constants.Job.ApprovalStatus.DENIAL))
                    );
                } else if (requestNum == (byte) 6) {
                    predicate.add(
                            cb.equal(root.get("approvalStatus"), cb.literal(Constants.Job.ApprovalStatus.BLOCK))
                    );
                }
            }
            if (jobType != null) {
                predicate.add(cb.equal(root.get("jobType"), jobType));
            }
            if(searchColumn != null && searchValue != null){
                if (searchColumn.equals("all")) {
                    predicate.add(
                            cb.or(cb.like(root.get("clientName"), "%" + searchValue + "%"),
                                  cb.like(root.get("jobName"), "%" + searchValue + "%")));
                } else if (searchColumn.equals("clientName")) {
                    predicate.add(cb.like(root.get("clientName"), "%" + searchValue + "%"));
                } else if (searchColumn.equals("jobName")) {
                    predicate.add(cb.like(root.get("jobName"), "%" + searchValue + "%"));
                } else {
                    predicate.add(cb.like(root.get(searchColumn), "%" + searchValue + "%"));
                }
            }
            if(jobIds != null && jobIds.size() != 0){
                predicate.add(root.get("id").in(jobIds));
            }else if(jobIds != null && jobIds.size() == 0){
                predicate.add(root.get("id").in(0));
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        }, sort, direction, pageRequest).map(ClientJobDto::new);
    }

}
