package dev.chidesign.lightschedule.db;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Light {
    @Id
    private String id;
    private String onUrl;
    private String onSchedule;
    private String offUrl;
    private String offSchedule;
    private String statusUrl;
}
