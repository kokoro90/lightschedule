package dev.chidesign.lightschedule.controller;

import dev.chidesign.lightschedule.schedule.SetupJobs;
import dev.chidesign.lightschedule.service.ConfigService;
import dev.chidesign.lightschedule.service.LightService;
import jakarta.annotation.Resource;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.impl.matchers.GroupMatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import ca.rmen.sunrisesunset.SunriseSunset;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

@RestController
public class LightController {

    @Autowired
    private SchedulerFactoryBean quartzScheduler;

    @Resource
    ConfigService configService;

    @Resource
    LightService lightService;

    @Resource
    SetupJobs setupJobs;

    @GetMapping("room/{power}")
    public String getRoom(@PathVariable("power") String power) {
        RestTemplate template = new RestTemplate();
        String url = "http://192.168.1.24/";
        ResponseEntity<String> response
                = template.getForEntity(url + power, String.class);
        return response.getBody();
    }

    @GetMapping("light/{light}/{power}")
    public String getRoom(@PathVariable("light") String light, @PathVariable("power") String power) {
        RestTemplate template = new RestTemplate();
        String url = lightService.getUrl(light, power);
        ResponseEntity<String> response
                = template.getForEntity(url, String.class);
        return response.getBody();
    }

    @GetMapping("live")
    public String getLive() {
        return Boolean.toString(configService.getLive());
    }

    @GetMapping("schedulejobs")
    public String scheduleJob() {
        setupJobs.scheduleJobs();
        return "Started jobs";
    }

    @GetMapping("jobs")
    public String showJobs() {
        Scheduler scheduler = quartzScheduler.getScheduler();
        StringBuilder stringBuilder = new StringBuilder();

        try {
            for (JobKey jobKey : scheduler.getJobKeys(GroupMatcher.jobGroupEquals(configService.getGroupName()))) {
                String jobName = jobKey.getName();
                String jobGroup = jobKey.getGroup();

                //get job's trigger
                List<Trigger> triggers = (List<Trigger>) scheduler.getTriggersOfJob(jobKey);
                Date nextFireTime = triggers.get(0).getNextFireTime();

                stringBuilder.append("job ")
                        .append(jobName)
                        .append(" will be executed at: ")
                        .append(nextFireTime)
                        .append("\n");

            }
        } catch(SchedulerException se) {
            return "Unable to show schedule";
        }

        return stringBuilder.toString();
    }

    @GetMapping("sunrisesunset")
    public String getSunRiseSunSet() {
        double latitude = configService.getLatitude();
        double longitude = configService.getLongitude();
        TimeZone tz = TimeZone.getTimeZone("America/Chicago");
        Calendar day = Calendar.getInstance(tz);
        Calendar[] result = SunriseSunset.getSunriseSunset(day, latitude, longitude);
        return printCalendars(tz, result);
    }

    private String printCalendar(TimeZone tz, Calendar cal) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss zzzz");
        simpleDateFormat.setTimeZone(tz);
        return simpleDateFormat.format(cal.getTime());
    }

    private String printCalendars(TimeZone tz, Calendar[] calendars) {
        if (calendars == null) {
            return null;
        }

        return "Sunrise: " + printCalendar(tz, calendars[0]) + "\n" + "Sunset: " + printCalendar(tz, calendars[1]);
    }
}
