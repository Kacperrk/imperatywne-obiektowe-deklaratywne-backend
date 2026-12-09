package com.library.mvc.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.mvc.TestcontainersConfiguration;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class AppUserRepositoryTest {

  private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
  private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 5, 17);
  private static final String PASSWORD_HASH = "not-a-real-password-hash";

  @Autowired private AppUserRepository appUserRepository;
  @Autowired private TestEntityManager entityManager;

  @Test
  void savesAndLoadsReader() {
    AppUser reader =
        appUserRepository.saveAndFlush(
            AppUser.newReader("R-0000001", "Anna", "Nowak", BIRTH_DATE, NOW));
    entityManager.clear();

    AppUser loaded = appUserRepository.findById(reader.getId()).orElseThrow();
    assertThat(loaded.getReaderRoleNumber()).isEqualTo("R-0000001");
    assertThat(loaded.getLibrarianRoleNumber()).isNull();
    assertThat(loaded.getAdminRoleNumber()).isNull();
    assertThat(loaded.getFirstName()).isEqualTo("Anna");
    assertThat(loaded.getLastName()).isEqualTo("Nowak");
    assertThat(loaded.getBirthDate()).isEqualTo(BIRTH_DATE);
    assertThat(loaded.getEmail()).isNull();
    assertThat(loaded.isEmailVerified()).isFalse();
    assertThat(loaded.isEmailRemindersConsent()).isFalse();
    assertThat(loaded.getPasswordHash()).isNull();
    assertThat(loaded.isMustChangePassword()).isFalse();
    assertThat(loaded.getFailedLoginCount()).isZero();
    assertThat(loaded.getLoginLockedUntil()).isNull();
    assertThat(loaded.getBorrowingBlockedUntil()).isNull();
    assertThat(loaded.getStatus()).isEqualTo(AppUserStatus.ACTIVE);
    assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
    assertThat(loaded.getVersion()).isZero();
  }

  @Test
  void savesAndLoadsLibrarianWithTemporaryPassword() {
    AppUser librarian =
        appUserRepository.saveAndFlush(
            AppUser.newLibrarian(
                "L-0000001",
                "Jan",
                "Kowalski",
                BIRTH_DATE,
                "jan.kowalski@example.com",
                PASSWORD_HASH,
                NOW));
    entityManager.clear();

    AppUser loaded = appUserRepository.findById(librarian.getId()).orElseThrow();
    assertThat(loaded.getLibrarianRoleNumber()).isEqualTo("L-0000001");
    assertThat(loaded.getReaderRoleNumber()).isNull();
    assertThat(loaded.getAdminRoleNumber()).isNull();
    assertThat(loaded.getEmail()).isEqualTo("jan.kowalski@example.com");
    assertThat(loaded.getPasswordHash()).isEqualTo(PASSWORD_HASH);
    assertThat(loaded.isMustChangePassword()).isTrue();
    assertThat(loaded.getStatus()).isEqualTo(AppUserStatus.ACTIVE);
  }

  @Test
  void savesAndLoadsAdminWithTemporaryPassword() {
    AppUser admin =
        appUserRepository.saveAndFlush(
            AppUser.newAdmin(
                "A-0000001",
                "Ewa",
                "Wiśniewska",
                BIRTH_DATE,
                "ewa.wisniewska@example.com",
                PASSWORD_HASH,
                NOW));
    entityManager.clear();

    AppUser loaded = appUserRepository.findById(admin.getId()).orElseThrow();
    assertThat(loaded.getAdminRoleNumber()).isEqualTo("A-0000001");
    assertThat(loaded.getReaderRoleNumber()).isNull();
    assertThat(loaded.getLibrarianRoleNumber()).isNull();
    assertThat(loaded.getEmail()).isEqualTo("ewa.wisniewska@example.com");
    assertThat(loaded.getPasswordHash()).isEqualTo(PASSWORD_HASH);
    assertThat(loaded.isMustChangePassword()).isTrue();
    assertThat(loaded.getStatus()).isEqualTo(AppUserStatus.ACTIVE);
  }
}
