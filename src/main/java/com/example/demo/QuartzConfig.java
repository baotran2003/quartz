package com.example.demo;

import org.quartz.spi.TriggerFiredBundle;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;

import java.util.Properties;

import javax.sql.DataSource;

@Configuration
public class QuartzConfig {

    @Bean
    public SpringBeanJobFactory springBeanJobFactory(ApplicationContext applicationContext) {
        AutowiringSpringBeanJobFactory jobFactory = new AutowiringSpringBeanJobFactory();
        jobFactory.setApplicationContext(applicationContext);
        return jobFactory;
    }

    // Tạo + quản lý Quartz Scheduler
    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(SpringBeanJobFactory springBeanJobFactory, 
                                                     DataSource dataSource) {
        SchedulerFactoryBean schedulerFactoryBean = new SchedulerFactoryBean();
        schedulerFactoryBean.setJobFactory(springBeanJobFactory);   // custom jobFactory
        schedulerFactoryBean.setDataSource(dataSource);             // JDBC persistence
        schedulerFactoryBean.setOverwriteExistingJobs(true);
        schedulerFactoryBean.setAutoStartup(true);
        schedulerFactoryBean.setWaitForJobsToCompleteOnShutdown(true);
        schedulerFactoryBean.setStartupDelay(5); // Đợi 5 giây trước khi start scheduler

        Properties properties = new Properties();
        properties.setProperty("org.quartz.scheduler.instanceName", "FlashSaleScheduler");
        properties.setProperty("org.quartz.scheduler.instanceId", "AUTO");
        
        // JobStore config
        properties.setProperty("org.quartz.jobStore.useProperties", "true");
        properties.setProperty("org.quartz.jobStore.class", "org.springframework.scheduling.quartz.LocalDataSourceJobStore");
        properties.setProperty("org.quartz.jobStore.driverDelegateClass", "org.quartz.impl.jdbcjobstore.PostgreSQLDelegate");
        properties.setProperty("org.quartz.jobStore.tablePrefix", "QRTZ_");
        properties.setProperty("org.quartz.jobStore.isClustered", "false");
        
        
        // ThreadPool config
        properties.setProperty("org.quartz.threadPool.class", "org.quartz.simpl.SimpleThreadPool");
        properties.setProperty("org.quartz.threadPool.threadCount", "10");
        
        schedulerFactoryBean.setQuartzProperties(properties);
        return schedulerFactoryBean;
    }

    // Custom JobFactory để hỗ trợ @Autowired trong Quartz Jobs
    public static class AutowiringSpringBeanJobFactory extends SpringBeanJobFactory {

        // Component cua spring co kha nang autowire duoc
        private AutowireCapableBeanFactory beanFactory;

        // Thiết lập ApplicationContext để lấy BeanFactory
        public void setApplicationContext(ApplicationContext context) {
            beanFactory = context.getAutowireCapableBeanFactory();
        }

        // Override phương thức tạo Job instance để tự động wire dependencies
        @Override
        protected Object createJobInstance(TriggerFiredBundle bundle) throws Exception {
            Object jobInstance = super.createJobInstance(bundle);
            beanFactory.autowireBean(jobInstance);

            //Return Job đã có đầy đủ dependencies (VD: FlashSaleRepository)
            return jobInstance;
        }
    }
}
