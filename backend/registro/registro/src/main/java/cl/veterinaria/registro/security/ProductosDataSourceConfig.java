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
        basePackages = "cl.veterinaria.registro.repository.ProductosRepository",
        entityManagerFactoryRef = "productosEntityManagerFactory",
        transactionManagerRef = "productosTransactionManager"
)
public class ProductosDataSourceConfig {

    @Bean(name = "productosDataSource")
    @ConfigurationProperties(prefix = "app.datasource.productos")
    public DataSource productosDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "productosEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean productosEntityManagerFactory(
            @Qualifier("productosDataSource") DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("cl.veterinaria.registro.model.Productos");
        em.setPersistenceUnitName("productosPU");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "validate");
        em.setJpaPropertyMap(properties);

        return em;
    }

    @Bean(name = "productosTransactionManager")
    public PlatformTransactionManager productosTransactionManager(
            @Qualifier("productosEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}