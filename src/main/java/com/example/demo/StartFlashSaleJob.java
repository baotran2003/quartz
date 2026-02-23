package com.example.demo;

import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StartFlashSaleJob implements Job {
    
    @Autowired
    private FlashSaleRepository flashSaleRepository;
    
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap jobDataMap = context.getJobDetail().getJobDataMap();
        Long flashSaleId = jobDataMap.getLong("flashSaleId");   // lay value theo key co the = 5 chang han
        
        log.info("Starting flash sale with ID: {}", flashSaleId);
        
        flashSaleRepository.findById(flashSaleId).ifPresent(flashSale -> {
            flashSale.setActive(true);
            flashSaleRepository.save(flashSale);
            log.info("Flash sale {} is now ACTIVE: {}", flashSaleId, flashSale.getProductName());
        });
    }
}
