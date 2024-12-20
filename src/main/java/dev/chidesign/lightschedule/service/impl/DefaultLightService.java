package dev.chidesign.lightschedule.service.impl;

import dev.chidesign.lightschedule.db.Light;
import dev.chidesign.lightschedule.db.LightRepository;
import dev.chidesign.lightschedule.service.LightService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DefaultLightService implements LightService {
    @Resource
    LightRepository repository;

    public String getUrl(String id, String action) {
        Optional<Light> optionalLight = repository.findById(id);
        Light light = optionalLight.orElse(null);

        return switch (action) {
            case "on" -> null != light ? light.getOnUrl() : "";
            case "off" -> null != light ? light.getOffUrl() : "";
            case "status" -> null != light ? light.getStatusUrl() : "";
            default -> "";
        };
    }

    public List<Light> getLights() {
        return repository.findAll();
    }
}
