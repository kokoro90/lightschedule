package dev.chidesign.lightschedule.service.impl;

import dev.chidesign.lightschedule.db.ConfigItem;
import dev.chidesign.lightschedule.db.ConfigItemRepository;
import dev.chidesign.lightschedule.service.ConfigService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DefaultConfigService implements ConfigService {
    @Resource
    private ConfigItemRepository repository;

    public boolean getLive() {
        String live = retrieveConfig("live");

        if(StringUtils.isEmpty(live)) {
            live = "false";
            saveConfig("live", live);
        }

        return StringUtils.equalsIgnoreCase(live, "true");
    }

    public double getLatitude() {
        String latString = retrieveConfig("latitude");

        if(StringUtils.isEmpty(latString)) {
            latString = "41.8781";
            saveConfig("latitude", latString);
        }

        return Double.parseDouble(latString);
    }

    public double getLongitude() {
        String longString = retrieveConfig("longitude");

        if(StringUtils.isEmpty(longString)) {
            longString = "-87.6298";
            saveConfig("longitude", longString);
        }

        return Double.parseDouble(longString);
    }

    public String getTimeZone() {
        String timeZone = retrieveConfig("timezone");

        if(StringUtils.isEmpty(timeZone)) {
            timeZone = "America/Chicago";
            saveConfig("timezone", timeZone);
        }

        return timeZone;
    }

    public String getGroupName() {
        String groupName = retrieveConfig("groupname");

        if(StringUtils.isEmpty(groupName)) {
            groupName = "lights";
            saveConfig("groupname", groupName);
        }

        return groupName;
    }

    private String retrieveConfig(String item) {
        Optional<ConfigItem> optionalItem = repository.findById(item);
        ConfigItem configItem = optionalItem.orElse(new ConfigItem("", ""));

        return configItem.getValue();
    }

    private void saveConfig(String id, String value) {
        repository.save(new ConfigItem(id, value));
    }
}
