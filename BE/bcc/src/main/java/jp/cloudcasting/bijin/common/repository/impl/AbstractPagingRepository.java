package jp.cloudcasting.bijin.common.repository.impl;

import java.util.List;
import java.util.function.BiFunction;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Predicate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specifications;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import jp.cloudcasting.bijin.common.crypto.CryptoUtil;
import jp.cloudcasting.bijin.common.entity.CryptColumns;
import jp.cloudcasting.bijin.common.repository.PagingRepository;
import jp.cloudcasting.bijin.common.util.EntityUtil;

public abstract class AbstractPagingRepository<T extends CryptColumns> implements PagingRepository<T> {

    @Autowired
    JpaSpecificationExecutor<T> jpa;

    private List<String> cryptColumns;

    @SafeVarargs
    public AbstractPagingRepository(T... entity) {
    	@SuppressWarnings("unchecked")
        Class<T> clazz = (Class<T>) entity.getClass().getComponentType();
        try {
            cryptColumns = clazz.newInstance().cryptColumns();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Page<T> getPage(List<String> sort, Sort.Direction direction, Pageable pageable) {
        return findAll((table, cb) -> null, sort, direction, pageable);
    }
    
    @Override
    public Page<T> getPage(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return findAll( where, sort, direction, pageable);
    }

    @Override
    public Page<T> getPageById(Long id, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return findAll((table, cb) -> cb.equal(table.get("id"), id), sort, direction, pageable);
    }

    @Override
    public Page<T> getPageLike(List<String> search, String value, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return findAll((table, cb) -> cb.like(toExpression(search, table, cb), "%" + value + "%"), sort, direction, pageable);
    }

    protected Page<T> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return jpa.findAll(
                Specifications.where((root, query, cb) -> {
                    query.orderBy(toOrder(sort, direction, root::get, cb));
                    return where.apply(root::get, cb);
                }),
                pageable);
    }

    protected Order toOrder(List<String> sort, Sort.Direction direction, TableExpression table, CriteriaBuilder cb) {
        return EntityUtil.toOrder(sort, direction, new CryptTableExpression(table, cb), cb);
    }

    protected Expression<String> toExpression(List<String> columns, TableExpression table, CriteriaBuilder cb) {
        return EntityUtil.toExpression(columns, new CryptTableExpression(table, cb), cb);
    }

    protected class CryptTableExpression implements TableExpression {
        private TableExpression tableExpression;
        private CriteriaBuilder cb;

        public CryptTableExpression(TableExpression tableExpression, CriteriaBuilder cb) {
			this.tableExpression = tableExpression;
			this.cb = cb;
		}

		@Override
        public Expression<String> get(String column) {
            return cryptColumns.contains(column)
                    ? CryptoUtil.getDecryptSpecification(tableExpression, column, cb)
                    : tableExpression.get(column);
        }
    }
}