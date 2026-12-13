package cl.veterinaria.registro.security;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "cl.veterinaria.registro.repository.MascotasRepository",
        entityManagerFactoryRef = "mascotasEntityManagerFactory",
        transactionManagerRef = "mascotasTransactionManager"
)
public class MascotasDataSourceConfig {

    @Bean(name = "mascotasDataSource")
    @ConfigurationProperties(prefix = "app.datasource.mascotas")
    public DataSource mascotasDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "mascotasEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean mascotasEntityManagerFactory(
            @Qualifier("mascotasDataSource") DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("cl.veterinaria.registro.model.MascotasModel");
        em.setPersistenceUnitName("mascotasPU");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "validate");
        em.setJpaPropertyMap(properties);

        return em;
    }

    @Bean(name = "mascotasTransactionManager")
    public PlatformTransactionManager mascotasTransactionManager(
            @Qualifier("mascotasEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}