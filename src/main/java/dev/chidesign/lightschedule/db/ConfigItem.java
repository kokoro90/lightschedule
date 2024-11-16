package dev.chidesign.lightschedule.db;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class ConfigItem {
    @Id
    private String id;
    private String value;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public ConfigItem() {
    }

    public ConfigItem(String id, String value) {
        this.id = id;
        this.value = value;
    }
}
