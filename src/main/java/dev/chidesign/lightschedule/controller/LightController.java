package dev.chidesign.lightschedule.controller;

import dev.chidesign.lightschedule.service.ConfigService;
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

    @GetMapping("room/{power}")
    public String getRoom(@PathVariable("power") String power) {
        RestTemplate template = new RestTemplate();
        String url = "http://192.168.1.24/";
        ResponseEntity<String> response
                = template.getForEntity(url + power, String.class);
        return response.getBody();
    }

    @GetMapping("live")
    public String getLive() {
        return Boolean.toString(configService.getLive());
    }

    @GetMapping("sunrise")
    public String getSunRise() {
        double latitude = 41.8781;
        double longitude = -87.6298;
        TimeZone tz = TimeZone.getTimeZone("America/Chicago");
        Calendar day = Calendar.getInstance(tz);
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
//        sdf.setTimeZone(tz);
//        day.set(Calendar.HOUR_OF_DAY, 12);
        Calendar[] result = SunriseSunset.getSunriseSunset(day, latitude, longitude);
        Calendar[] sunriseSunset = ca.rmen.sunrisesunset.SunriseSunset.getSunriseSunset(Calendar.getInstance(), 41.8781, -87.6298);
        System.out.println("Sunrise at: " + sunriseSunset[0].getTime());
        System.out.println("Sunset at: " + sunriseSunset[1].getTime());
        return printCalendars(tz, result);
    }

    private String printCalendar(TimeZone tz, Calendar cal) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss zzzz");
        simpleDateFormat.setTimeZone(tz);
        return simpleDateFormat.format(cal.getTime());
    }

    private String printCalendars(TimeZone tz, Calendar[] calendars) {
        if (calendars == null) {
            System.out.println("N/A");
            return null;
        }
        return printCalendar(tz, calendars[0]) + "\n" + printCalendar(tz, calendars[1]);
    }
}
