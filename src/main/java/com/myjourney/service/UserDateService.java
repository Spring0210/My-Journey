package com.myjourney.service;

import com.myjourney.exception.AppException;
import com.myjourney.model.User;
import com.myjourney.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;

// Resolves calendar dates in each user's own timezone.
//
// The server runs on UTC, so a bare LocalDate.now() files an evening journal
// entry (e.g. 6pm in Los Angeles = 02:00Z next day) under tomorrow. The web
// app reports the browser's IANA zone after login; anything that needs
// "the user's today" without a browser in the loop (MCP, in-app agent)
// goes through here instead of calling LocalDate.now() directly.
@Service
public class UserDateService {

    private final UserRepository userRepository;
    private final Clock clock;

    public UserDateService(UserRepository userRepository, Clock clock) {
        this.userRepository = userRepository;
        this.clock = clock;
    }

    // Today's date in the user's stored zone. Falls back to the clock's zone
    // (server default) when the user has never synced a zone or the stored
    // value is no longer a valid id -- never fails document creation over it.
    public LocalDate today(Integer userId) {
        ZoneId zone = userRepository.findById(userId)
                .map(User::getTimezone)
                .map(UserDateService::parseZoneOrNull)
                .orElse(clock.getZone());
        return LocalDate.now(clock.withZone(zone));
    }

    // Stores the browser-reported zone. Rejects anything that is not a
    // resolvable zone id so bad input can't silently fall back later.
    public void updateTimezone(Integer userId, String timezone) {
        if (timezone == null || timezone.isBlank()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Timezone is required");
        }
        String trimmed = timezone.trim();
        if (parseZoneOrNull(trimmed) == null) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Unknown timezone: " + trimmed);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));
        user.setTimezone(trimmed);
        userRepository.save(user);
    }

    private static ZoneId parseZoneOrNull(String id) {
        try {
            return ZoneId.of(id);
        } catch (DateTimeException e) {
            return null;
        }
    }
}
