package com.thuwaiba.cashFlow.other;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class TimeUtil {

        private static final ZoneId TZ =
                ZoneId.of("Africa/Dar_es_Salaam");

        private TimeUtil() {}

        public static LocalDateTime now() {
            return LocalDateTime.now(TZ);
        }


}
