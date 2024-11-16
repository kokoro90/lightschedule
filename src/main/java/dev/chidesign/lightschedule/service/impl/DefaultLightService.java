package dev.chidesign.lightschedule.service.impl;

import dev.chidesign.lightschedule.db.Light;
import dev.chidesign.lightschedule.db.LightRepository;
import dev.chidesign.lightschedule.service.LightService;
import jakarta.annotation.Resource;

import java.util.Optional;

public class DefaultLightService implements LightService {
    @Resource
    LightRepository repository;

    public String getUrl(String id, String action) {
        Optional<Light> optionalLight = repository.findById(id);
        Light light = optionalLight.orElse(null);

        return switch (action) {
            case "on" -> null != light ? light.getOn() : "";
            case "off" -> null != light ? light.getOff() : "";
            default -> "";
        };
    }
}
