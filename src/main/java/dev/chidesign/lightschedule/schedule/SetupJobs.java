package dev.chidesign.lightschedule.schedule;

import ca.rmen.sunrisesunset.SunriseSunset;
import dev.chidesign.lightschedule.cronjobs.job.LightJob;
import dev.chidesign.lightschedule.db.Light;
import dev.chidesign.lightschedule.service.ConfigService;
import dev.chidesign.lightschedule.service.LightService;
import jakarta.annotation.Resource;
import org.quartz.JobBuilder;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.TimeZone;

@Component
public class SetupJobs {

    Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private ConfigService configService;

    @Resource
    private LightService lightService;

    @Autowired
    private SchedulerFactoryBean quartzScheduler;

    public void scheduleJobs() {
        TimeZone tz = TimeZone.getTimeZone(configService.getTimeZone());
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss zzzz");
        simpleDateFormat.setTimeZone(tz);
        Scheduler scheduler = quartzScheduler.getScheduler();
        Calendar[] sunriseSunset = getSunriseSunset();
        Calendar now = Calendar.getInstance(tz);
        Calendar onScheduledTime = Calendar.getInstance(tz);
        Calendar offScheduledTime = Calendar.getInstance(tz);
        Random random = new Random();
        int randomAdjust;
        String groupName = configService.getGroupName();

        for(Light light: lightService.getLights()) {
            randomAdjust = -15 + random.nextInt(30);

            if(light.getOnSchedule().equals("sunset")) {
                onScheduledTime = sunriseSunset[1];
            } else {
                onScheduledTime.set(Calendar.HOUR_OF_DAY, Integer.parseInt(light.getOnSchedule()));
                onScheduledTime.set(Calendar.MINUTE, 0);
            }

            onScheduledTime.add(Calendar.MINUTE, randomAdjust);

            if(light.getOffSchedule().equals("sunrise")) {
                offScheduledTime = sunriseSunset[0];
            } else {
                offScheduledTime.set(Calendar.HOUR_OF_DAY, Integer.parseInt(light.getOffSchedule()));
                offScheduledTime.set(Calendar.MINUTE, 0);
            }

            offScheduledTime.add(Calendar.MINUTE, randomAdjust);

            try {
                if(onScheduledTime.after(now)) {
                    logger.info("Scheduling light {} to be turned on at {}", light.getId(), simpleDateFormat.format(onScheduledTime.getTime()));
                    scheduler.scheduleJob(JobBuilder.newJob(LightJob.class)
                            .usingJobData("url", light.getOnUrl())
                            .withIdentity(light.getId() + "_on", groupName)
                            .build(), TriggerBuilder.newTrigger()
                            .startAt(onScheduledTime.getTime())
                            .build());
                }

                if(offScheduledTime.after(now)) {
                    logger.info("Scheduling light {} to be turned off at {}", light.getId(), simpleDateFormat.format(offScheduledTime.getTime()));
                    scheduler.scheduleJob(JobBuilder.newJob(LightJob.class)
                            .usingJobData("url", light.getOffUrl())
                            .withIdentity(light.getId() + "_off", groupName)
                            .build(), TriggerBuilder.newTrigger()
                            .startAt(offScheduledTime.getTime())
                            .build());
                }

                if((now.after(onScheduledTime) && now.before(offScheduledTime))
                        || (now.after(onScheduledTime) && now.after(offScheduledTime) && offScheduledTime.before(onScheduledTime))) {
                    logger.info("Turning light {} on as part of setting up jobs", light.getId());
                    scheduler.scheduleJob(JobBuilder.newJob(LightJob.class)
                            .usingJobData("url", light.getOnUrl())
                            .withIdentity(light.getId() + "on_immediate", groupName)
                            .build(), TriggerBuilder.newTrigger()
                            .startAt(new Date())
                            .build());
                } else if (now.after(offScheduledTime) && now.before(onScheduledTime)) {
                    logger.info("Turning light {} off as part of setting up jobs", light.getId());
                    scheduler.scheduleJob(JobBuilder.newJob(LightJob.class)
                            .usingJobData("url", light.getOffUrl())
                            .withIdentity(light.getId() + "off_immediate", groupName)
                            .build(), TriggerBuilder.newTrigger()
                            .startAt(new Date())
                            .build());
                }
            } catch (SchedulerException e) {
                logger.info("Problem scheduling job(s).  Stack trace: {}", Arrays.toString(e.getStackTrace()));
            }
        }

        try {
            scheduler.start();
        } catch(SchedulerException e) {
            logger.info("Problem starting scheduler.  Stack trace: {}", Arrays.toString(e.getStackTrace()));
        }
    }

    private Calendar[] getSunriseSunset() {
        double longitude = configService.getLongitude();
        double latitude = configService.getLatitude();

        return SunriseSunset.getSunriseSunset(Calendar.getInstance(), latitude, longitude);
    }
}
