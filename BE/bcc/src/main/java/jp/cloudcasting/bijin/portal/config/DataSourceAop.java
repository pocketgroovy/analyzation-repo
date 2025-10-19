package jp.cloudcasting.bijin.portal.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Aspect
@Order(-100) // To ensure execute before @Transactional
@Component
public class DataSourceAop {
  /**
   * Set datasource for method of controller does not contain transactional annotation.
   * @param proceedingJoinPoint
   * @return
   * @throws Throwable
   */
  @Around("execution(public * jp.cloudcasting.bijin..*.*(..)) && bean(*Controller) && !@annotation(org.springframework.transaction.annotation.Transactional)")
  public Object proceedForNotTransactionAnnotation(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
    try {
      DBContextHolder.slave();
      return proceedingJoinPoint.proceed();
    } finally {
      DBContextHolder.clear();
    }
  }

  /**
   * Set datasource for method of controller does contain transactional annotation.
   * @param proceedingJoinPoint
   * @param transactional
   * @return
   * @throws Throwable
   */
  @Around("execution(public * jp.cloudcasting.bijin..*.*(..)) && bean(*Controller) && @annotation(transactional)")
  public Object proceedForTransactionAnnotation(ProceedingJoinPoint proceedingJoinPoint, Transactional transactional) throws Throwable {
    return switchDb(proceedingJoinPoint, transactional);
  }

  @Around("execution(public * jp.cloudcasting.bijin.v2..*.*(..)) && bean(*ServiceImpl) && @annotation(transactional)")
  public Object switchServiceDb(ProceedingJoinPoint proceedingJoinPoint, Transactional transactional) throws Throwable {
    return switchDb(proceedingJoinPoint, transactional);
  }

  public Object switchDb(ProceedingJoinPoint proceedingJoinPoint, Transactional transactional) throws Throwable {
    try {
      if (!transactional.readOnly()) {
        DBContextHolder.master();
      }else {
        DBContextHolder.slave();
      }
      return proceedingJoinPoint.proceed();
    } finally {
      DBContextHolder.clear();
    }
  }
}
