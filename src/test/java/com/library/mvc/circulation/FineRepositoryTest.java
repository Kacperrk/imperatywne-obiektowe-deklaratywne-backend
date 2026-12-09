package com.library.mvc.circulation;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.mvc.TestcontainersConfiguration;
import com.library.mvc.catalog.Book;
import com.library.mvc.catalog.BookCopy;
import com.library.mvc.user.AppUser;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class FineRepositoryTest {

  private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
  private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 5, 17);

  @Autowired private FineRepository fineRepository;
  @Autowired private TestEntityManager entityManager;

  @Test
  void savesAndLoadsUnpaidOverdueFine() {
    Loan loan = persistLoan();

    Fine fine = fineRepository.saveAndFlush(Fine.overdue(loan, 4, new BigDecimal("2.00"), NOW));
    entityManager.clear();

    Fine loaded = fineRepository.findById(fine.getId()).orElseThrow();
    assertThat(loaded.getLoan().getId()).isEqualTo(loan.getId());
    assertThat(loaded.getType()).isEqualTo(FineType.OVERDUE);
    assertThat(loaded.getDaysOverdue()).isEqualTo(4);
    assertThat(loaded.getAmount()).isEqualByComparingTo("2.00");
    assertThat(loaded.getStatus()).isEqualTo(FineStatus.UNPAID);
    assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
    assertThat(loaded.getPaidAt()).isNull();
    assertThat(loaded.getPaymentMethod()).isNull();
    assertThat(loaded.getCollectedBy()).isNull();
    assertThat(loaded.getVersion()).isZero();
  }

  @Test
  void savesDamageFineWithoutDaysOverdue() {
    Loan loan = persistLoan();

    Fine fine = fineRepository.saveAndFlush(Fine.damage(loan, new BigDecimal("40.00"), NOW));
    entityManager.clear();

    Fine loaded = fineRepository.findById(fine.getId()).orElseThrow();
    assertThat(loaded.getType()).isEqualTo(FineType.DAMAGE);
    assertThat(loaded.getDaysOverdue()).isNull();
    assertThat(loaded.getAmount()).isEqualByComparingTo("40.00");
  }

  @Test
  void savesLossFineWithoutDaysOverdue() {
    Loan loan = persistLoan();

    Fine fine = fineRepository.saveAndFlush(Fine.loss(loan, new BigDecimal("59.99"), NOW));
    entityManager.clear();

    Fine loaded = fineRepository.findById(fine.getId()).orElseThrow();
    assertThat(loaded.getType()).isEqualTo(FineType.LOSS);
    assertThat(loaded.getDaysOverdue()).isNull();
    assertThat(loaded.getAmount()).isEqualByComparingTo("59.99");
  }

  private Loan persistLoan() {
    AppUser reader =
        entityManager.persist(AppUser.newReader("R-0000001", "Anna", "Nowak", BIRTH_DATE, NOW));
    AppUser librarian =
        entityManager.persist(
            AppUser.newLibrarian(
                "L-0000001",
                "Jan",
                "Kowalski",
                BIRTH_DATE,
                "jan.kowalski@example.com",
                "not-a-real-password-hash",
                NOW));
    Book book =
        entityManager.persist(
            new Book("The Hobbit", "J. R. R. Tolkien", null, null, null, null, NOW));
    BookCopy copy = entityManager.persist(new BookCopy(book, "00000001", null, null, NOW));
    return entityManager.persist(
        Loan.fromShelf(reader, copy, librarian, NOW, NOW.plus(Duration.ofDays(30))));
  }
}
