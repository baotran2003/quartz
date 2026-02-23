package com.example.demo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashSaleSchedulerService {
    
    private final Scheduler scheduler;
    private static final ZoneId VIETNAM_TIMEZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    
    /**
     * Schedule start and end jobs for a flash sale
     */
    public void scheduleFlashSale(FlashSale flashSale) {
        try {
            // Schedule START job
            scheduleStartJob(flashSale);
            
            // Schedule END job
            scheduleEndJob(flashSale);
            
            log.info("Scheduled flash sale jobs for: {} (ID: {})", flashSale.getProductName(), flashSale.getId());
        } catch (SchedulerException e) {
            log.error("Error scheduling flash sale jobs for ID: {}", flashSale.getId(), e);
            throw new RuntimeException("Failed to schedule flash sale", e);
        }
    }
    
    /**
     * Schedule job to start flash sale
     */
    private void scheduleStartJob(FlashSale flashSale) throws SchedulerException {
        String jobName = "start-flashsale-" + flashSale.getId();
        String groupName = "flashsale-group";

        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put("flashSaleId", String.valueOf(flashSale.getId()));
        
        JobDetail jobDetail = JobBuilder.newJob(StartFlashSaleJob.class)
                .withIdentity(jobName, groupName)
                .usingJobData(jobDataMap)
                .build();
        
        Date startDate = Date.from(flashSale.getStartTime().atZone(VIETNAM_TIMEZONE).toInstant());

        // trigger = khi nao job run
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity("trigger-start-" + flashSale.getId(), groupName)
                .startAt(startDate)
                .build();
        
        scheduler.scheduleJob(jobDetail, trigger);
        log.info("Scheduled START job for flash sale {} at {}", flashSale.getId(), flashSale.getStartTime());
    }
    
    /**
     * Schedule job to end flash sale
     */
    private void scheduleEndJob(FlashSale flashSale) throws SchedulerException {
        String jobName = "end-flashsale-" + flashSale.getId();
        String groupName = "flashsale-group";

        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put("flashSaleId", String.valueOf(flashSale.getId()));
        
        JobDetail jobDetail = JobBuilder.newJob(EndFlashSaleJob.class)
                .withIdentity(jobName, groupName)
                .usingJobData(jobDataMap)
                .build();
        
        Date endDate = Date.from(flashSale.getEndTime().atZone(VIETNAM_TIMEZONE).toInstant());
        
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity("trigger-end-" + flashSale.getId(), groupName)
                .startAt(endDate)
                .build();
        
        scheduler.scheduleJob(jobDetail, trigger);
        log.info("Scheduled END job for flash sale {} at {}", flashSale.getId(), flashSale.getEndTime());
    }
    
    /**
     * Unschedule all jobs for a flash sale
     */
    public void unscheduleFlashSale(Long flashSaleId) {
        try {
            String groupName = "flashsale-group";
            
            // Unschedule start job
            JobKey startJobKey = JobKey.jobKey("start-flashsale-" + flashSaleId, groupName);
            scheduler.deleteJob(startJobKey);
            
            // Unschedule end job
            JobKey endJobKey = JobKey.jobKey("end-flashsale-" + flashSaleId, groupName);
            scheduler.deleteJob(endJobKey);
            
            log.info("Unscheduled flash sale jobs for ID: {}", flashSaleId);
        } catch (SchedulerException e) {
            log.error("Error unscheduling flash sale jobs for ID: {}", flashSaleId, e);
        }
    }
    
    /**
     * Reschedule jobs when flash sale is updated
     */
    public void rescheduleFlashSale(FlashSale flashSale) {
        unscheduleFlashSale(flashSale.getId());
        scheduleFlashSale(flashSale);
    }
}
