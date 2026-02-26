package com.seat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "booking")
public class BookingProperties {

    private int maxDaysInAdvance = 14;
    private int totalSeats = 50;
    private int floaterCutoffHour = 15;

    public int getMaxDaysInAdvance() {
        return maxDaysInAdvance;
    }

    public void setMaxDaysInAdvance(int maxDaysInAdvance) {
        this.maxDaysInAdvance = maxDaysInAdvance;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getFloaterCutoffHour() {
        return floaterCutoffHour;
    }

    public void setFloaterCutoffHour(int floaterCutoffHour) {
        this.floaterCutoffHour = floaterCutoffHour;
    }
}
