package cl.veterinaria.registro.security;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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
        basePackages = {
                "cl.veterinaria.registro.repository.UsuariosRepository",
                "cl.veterinaria.registro.repository.FormularioContactosRepository"
        },
        entityManagerFactoryRef = "registroEntityManagerFactory",
        transactionManagerRef = "registroTransactionManager"
)
public class RegistroDataSourceConfig {

    @Primary
    @Bean(name = "registroDataSource")
    @ConfigurationProperties(prefix = "app.datasource.registro")
    public DataSource registroDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Primary
    @Bean(name = "registroEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean registroEntityManagerFactory(
            @Qualifier("registroDataSource") DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan(
                "cl.veterinaria.registro.model.UsuariosModel",
                "cl.veterinaria.registro.model.FormularioContactoModel"
        );
        em.setPersistenceUnitName("registroPU");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "validate");
        em.setJpaPropertyMap(properties);

        return em;
    }

    @Primary
    @Bean(name = "registroTransactionManager")
    public PlatformTransactionManager registroTransactionManager(
            @Qualifier("registroEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}