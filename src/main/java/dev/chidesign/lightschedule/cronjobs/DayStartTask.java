package dev.chidesign.lightschedule.cronjobs;

import dev.chidesign.lightschedule.schedule.SetupJobs;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DayStartTask {

    @Resource
    private SetupJobs setupJobs;

    @Scheduled(cron = "0 0 0 * * *")
    public void firstTask() {
        setupJobs.scheduleJobs();
    }

}
