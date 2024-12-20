package dev.chidesign.lightschedule.controller;

import dev.chidesign.lightschedule.schedule.SetupJobs;
import dev.chidesign.lightschedule.service.ConfigService;
import dev.chidesign.lightschedule.service.LightService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import ca.rmen.sunrisesunset.SunriseSunset;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.TimeZone;

@RestController
public class LightController {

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

        return printCalendar(tz, calendars[0]) + "\n" + printCalendar(tz, calendars[1]);
    }
}
