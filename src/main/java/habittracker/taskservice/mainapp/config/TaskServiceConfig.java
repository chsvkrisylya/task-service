package habittracker.taskservice.mainapp.config;

import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        entityManagerFactoryRef = "taskServiceEntityManagerFactory",
        basePackages = {"habittracker.taskservice.mainapp.repository"},
        transactionManagerRef = "taskServiceTransactionManager"
)
public class TaskServiceConfig {

    @Primary
    @Bean
    @ConfigurationProperties("spring.datasource.task-service-db")
    public DataSourceProperties taskServiceDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "taskServiceDataSource")
    public DataSource taskServiceDataSource() {
        return taskServiceDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Primary
    @Bean(name = "liquibaseTaskService")
    public SpringLiquibase liquibaseTaskService(@Qualifier("taskServiceDataSource") DataSource taskServiceDataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(taskServiceDataSource);
        liquibase.setChangeLog("classpath:/db.changelog/db.changelog-master.yaml");
        return liquibase;
    }

    @Primary
    @Bean(name = "taskServiceEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean taskServiceEntityManagerFactory(
            EntityManagerFactoryBuilder builder
    ) {
        return builder.dataSource(taskServiceDataSource())
                .packages("habittracker.taskservice.mainapp")
                .persistenceUnit("task-service")
                .build();
    }

    @Primary
    @Bean("taskServiceTransactionManager")
    public PlatformTransactionManager taskServiceTransactionManager(@Qualifier("taskServiceEntityManagerFactory")
                                                                        LocalContainerEntityManagerFactoryBean
                                                                                taskServiceEntityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(taskServiceEntityManagerFactory.getObject());
        return transactionManager;
    }

}
