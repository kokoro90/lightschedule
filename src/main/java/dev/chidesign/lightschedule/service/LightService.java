package dev.chidesign.lightschedule.service;

import dev.chidesign.lightschedule.db.Light;

import java.util.List;

public interface LightService {
    String getUrl(String id, String action);
    List<Light> getLights();
}
