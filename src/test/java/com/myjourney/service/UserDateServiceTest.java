package com.myjourney.service;

import com.myjourney.exception.AppException;
import com.myjourney.model.User;
import com.myjourney.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

// Unit tests for per-user "today" resolution. Uses a fixed clock pinned to
// 2026-12-01T02:07Z -- the exact moment the original bug was observed: the
// server (UTC) thought it was Dec 1 while a user in America/Los_Angeles
// was still on Nov 30.
class UserDateServiceTest {

    private static final Instant BUG_INSTANT = Instant.parse("2026-12-01T02:07:00Z");

    private UserRepository userRepository;
    private UserDateService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        // Fixed clock whose default zone is UTC, mirroring the prod container.
        service = new UserDateService(userRepository, Clock.fixed(BUG_INSTANT, ZoneOffset.UTC));
    }

    private User userWithZone(String zone) {
        User u = new User();
        u.setId(7);
        u.setTimezone(zone);
        when(userRepository.findById(7)).thenReturn(Optional.of(u));
        return u;
    }

    @Test
    void today_usesUsersStoredTimezone() {
        userWithZone("America/Los_Angeles");

        assertThat(service.today(7)).isEqualTo(LocalDate.of(2026, 11, 30));
    }

    @Test
    void today_fallsBackToServerZoneWhenUserHasNoTimezone() {
        userWithZone(null);

        assertThat(service.today(7)).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    void today_fallsBackToServerZoneWhenStoredTimezoneIsInvalid() {
        // Defensive: a bad value that somehow got into the DB must not break
        // document creation.
        userWithZone("Not/AZone");

        assertThat(service.today(7)).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    void updateTimezone_persistsValidIanaZone() {
        User u = userWithZone(null);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateTimezone(7, "Asia/Shanghai");

        assertThat(u.getTimezone()).isEqualTo("Asia/Shanghai");
        verify(userRepository).save(u);
    }

    @Test
    void updateTimezone_rejectsUnknownZone() {
        userWithZone(null);

        assertThatThrownBy(() -> service.updateTimezone(7, "Mars/Olympus_Mons"))
                .isInstanceOf(AppException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateTimezone_rejectsBlank() {
        userWithZone(null);

        assertThatThrownBy(() -> service.updateTimezone(7, "  "))
                .isInstanceOf(AppException.class);
        verify(userRepository, never()).save(any());
    }
}
