package dev.chidesign.lightschedule.cronjobs.job;

import dev.chidesign.lightschedule.service.ConfigService;
import dev.chidesign.lightschedule.service.LightService;
import jakarta.annotation.Resource;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

public class LightJob implements Job {
    @Resource
    LightService lightService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap map = context.getJobDetail().getJobDataMap();
        map.getString("light");
    }
}
