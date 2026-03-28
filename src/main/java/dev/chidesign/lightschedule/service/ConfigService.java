package dev.chidesign.lightschedule.service;

public interface ConfigService {
    boolean getLive();
    double getLatitude();
    double getLongitude();
    String getTimeZone();
    String getGroupName();
}
