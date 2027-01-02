package com.ametrinstudios.ametrin.util;

import net.minecraft.SharedConstants;

@SuppressWarnings("unused")

public final class TimeHelper {
    public static int secondsToTicks(int seconds) {
        return seconds * SharedConstants.TICKS_PER_SECOND;
    }

    public static int minutesToTicks(int minutes) {
        return minutes * SharedConstants.TICKS_PER_MINUTE;
    }

    public static int hoursToTicks(int hours) {
        return minutesToTicks(hours * 60);
    }
}
