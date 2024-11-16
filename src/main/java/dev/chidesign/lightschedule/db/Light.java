package dev.chidesign.lightschedule.db;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Light {
    @Id
    private String id;
    private String on;
    private String off;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOn() {
        return on;
    }

    public void setOn(String on) {
        this.on = on;
    }

    public String getOff() {
        return off;
    }

    public void setOff(String off) {
        this.off = off;
    }

    public Light() {
    }

    public Light(String id, String on, String off) {
        this.id = id;
        this.on = on;
        this.off = off;
    }
}
