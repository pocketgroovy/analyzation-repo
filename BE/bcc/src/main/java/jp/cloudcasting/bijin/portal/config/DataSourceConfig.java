package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.common.enums.DatabaseType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Data sources configuration.
 */
@Configuration
@EnableJpaRepositories(basePackages = {
        "jp.cloudcasting.bijin.common.repository",
        "jp.cloudcasting.bijin.v2.repository",
})
@EnableTransactionManagement
public class DataSourceConfig{
  @Primary
  @Bean
  @ConfigurationProperties("spring.datasource")
  public DataSource masterDataSource() {
    return DataSourceBuilder.create().build();
  }

  @Bean
  @ConfigurationProperties("spring.second-datasource")
  public DataSource slaveDataSource() {
    return DataSourceBuilder.create().build();
  }

  @Bean
  public DataSource myRoutingDataSource() {
    Map<Object, Object> targetDataSources = new HashMap<>();
    targetDataSources.put(DatabaseType.MASTER, masterDataSource());
    targetDataSources.put(DatabaseType.SLAVE, slaveDataSource());
    MyRoutingDataSource myRoutingDataSource = new MyRoutingDataSource();
    myRoutingDataSource.setDefaultTargetDataSource(masterDataSource());
    myRoutingDataSource.setTargetDataSources(targetDataSources);
    myRoutingDataSource.afterPropertiesSet();
    return myRoutingDataSource;
  }

  @Bean(name = "entityManagerFactory")
  public LocalContainerEntityManagerFactoryBean entityManagerFactoryBean(
      EntityManagerFactoryBuilder builder) {
    return builder.dataSource(myRoutingDataSource()).packages(
            "jp.cloudcasting.bijin.common.entity",
            "jp.cloudcasting.bijin.v2.entity"
    ).build();
  }

  @Bean(name = "transactionManager")
  public JpaTransactionManager transactionManager(
      @Autowired @Qualifier("entityManagerFactory") LocalContainerEntityManagerFactoryBean entityManagerFactoryBean) {
    return new JpaTransactionManager(entityManagerFactoryBean.getObject());
  }
}
