package com.library.mvc.settings;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.mvc.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class SystemSettingsRepositoryTest {

  @Autowired private SystemSettingsRepository systemSettingsRepository;
  @Autowired private TestEntityManager entityManager;

  @Test
  void loadsDefaultsInsertedByMigration() {
    SystemSettings settings = systemSettingsRepository.findById(SystemSettings.ID).orElseThrow();

    assertThat(settings.getLoanPeriodDays()).isEqualTo(30);
    assertThat(settings.getMaxLoanCount()).isEqualTo(5);
    assertThat(settings.getReservationPeriodDays()).isEqualTo(3);
    assertThat(settings.getBorrowingBlockDaysAfterOverdue()).isEqualTo(3);
    assertThat(settings.getOverdueFinePerDay()).isEqualByComparingTo("0.50");
    assertThat(settings.getLostAfterOverdueDays()).isEqualTo(60);
    assertThat(settings.getDefaultReplacementFee()).isEqualByComparingTo("40.00");
    assertThat(settings.getReminderDaysBeforeDue()).isEqualTo(3);
    assertThat(settings.getVersion()).isZero();
  }

  @Test
  void incrementsVersionWhenUpdated() {
    SystemSettings settings = systemSettingsRepository.findById(SystemSettings.ID).orElseThrow();

    settings.setLoanPeriodDays(14);
    entityManager.flush();
    entityManager.clear();

    SystemSettings loaded = systemSettingsRepository.findById(SystemSettings.ID).orElseThrow();
    assertThat(loaded.getLoanPeriodDays()).isEqualTo(14);
    assertThat(loaded.getVersion()).isEqualTo(1);
  }
}
