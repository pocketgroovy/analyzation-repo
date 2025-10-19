package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.common.enums.DatabaseType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
public class DBContextHolder {
  private static final Logger LOGGER = LoggerFactory.getLogger(DBContextHolder.class);
  private static final ThreadLocal<DatabaseType> contextHolder = new ThreadLocal<>();

  /**
   * Set database type.
   * @param dbType
   */
  public static void set(DatabaseType dbType) {
    contextHolder.set(dbType);
  }

  /**
   * Get current database type.
   * @return MASTER or SLAVE
   */
  public static DatabaseType get() {
    return contextHolder.get();
  }

  /**
   * Set database status is master.
   */
  public static void master() {
    LOGGER.info("Switch to master database.");
    set(DatabaseType.MASTER);
  }

  /**
   * Set database status is slave.
   */
  public static void slave() {
    LOGGER.info("Switch to slave database.");
    set(DatabaseType.SLAVE);
  }

  public static void clear(){
    contextHolder.remove();
  }
}
