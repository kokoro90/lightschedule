package dev.chidesign.lightschedule.cronjobs.job;

import dev.chidesign.lightschedule.db.AuditTrail;
import dev.chidesign.lightschedule.db.AuditTrailRepository;
import dev.chidesign.lightschedule.service.ConfigService;
import jakarta.annotation.Resource;
import org.quartz.*;
import org.springframework.web.client.RestTemplate;

import java.util.Date;

@DisallowConcurrentExecution
public class LightJob implements Job {
    @Resource
    private ConfigService configService;

    @Resource
    private AuditTrailRepository auditTrailRepository;

    @Resource
    RestTemplate restTemplate;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {

        JobDataMap map = context.getJobDetail().getJobDataMap();


        if(configService.getLive()) {
            restTemplate.getForEntity(map.getString("url"), String.class);
        }

        auditTrailRepository.save(new AuditTrail(new Date(), map.getString("url")));
    }
}
