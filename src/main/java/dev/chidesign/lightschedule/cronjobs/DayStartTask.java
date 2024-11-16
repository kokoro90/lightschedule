package dev.chidesign.lightschedule.cronjobs;

import ca.rmen.sunrisesunset.SunriseSunset;
import dev.chidesign.lightschedule.service.ConfigService;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.TimeZone;

@Component
public class DayStartTask {
    @Resource
    private ConfigService configService;

    @Scheduled(cron = "0 31 18 * * *")
    public void firstTask() {
        scheduleJobs();
    }

    private void scheduleJobs() {
        Calendar[] sunriseSunset = getSunriseSunset();
        System.out.println("Sunrise: " + sunriseSunset[0].getTime());
        System.out.println("Sunset: " + sunriseSunset[1].getTime());

    }

    private Calendar[] getSunriseSunset() {
        double longitude = configService.getLongitude();
        double latitude = configService.getLatitude();

        return SunriseSunset.getSunriseSunset(Calendar.getInstance(), latitude, longitude);
    }
}
