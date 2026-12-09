package com.library.mvc.circulation;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.mvc.TestcontainersConfiguration;
import com.library.mvc.catalog.Book;
import com.library.mvc.catalog.BookCopy;
import com.library.mvc.user.AppUser;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class LoanRepositoryTest {

  private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
  private static final Instant DUE_AT = NOW.plus(Duration.ofDays(30));
  private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 5, 17);

  @Autowired private LoanRepository loanRepository;
  @Autowired private TestEntityManager entityManager;

  @Test
  void savesAndLoadsActiveLoanFromShelf() {
    AppUser reader = persistReader();
    AppUser librarian = persistLibrarian();
    BookCopy copy = persistBookCopy();

    Loan loan = loanRepository.saveAndFlush(Loan.fromShelf(reader, copy, librarian, NOW, DUE_AT));
    entityManager.clear();

    Loan loaded = loanRepository.findById(loan.getId()).orElseThrow();
    assertThat(loaded.getReader().getId()).isEqualTo(reader.getId());
    assertThat(loaded.getBookCopy().getId()).isEqualTo(copy.getId());
    assertThat(loaded.getReservation()).isNull();
    assertThat(loaded.getStatus()).isEqualTo(LoanStatus.ACTIVE);
    assertThat(loaded.getLoanedAt()).isEqualTo(NOW);
    assertThat(loaded.getDueAt()).isEqualTo(DUE_AT);
    assertThat(loaded.getClosedAt()).isNull();
    assertThat(loaded.getReturnCondition()).isNull();
    assertThat(loaded.getReminderSentAt()).isNull();
    assertThat(loaded.getIssuedBy().getId()).isEqualTo(librarian.getId());
    assertThat(loaded.getClosedBy()).isNull();
    assertThat(loaded.getVersion()).isZero();
  }

  @Test
  void savesLoanFromReservationWithReservationsReaderAndCopy() {
    AppUser reader = persistReader();
    AppUser librarian = persistLibrarian();
    BookCopy copy = persistBookCopy();
    Reservation reservation =
        entityManager.persist(new Reservation(reader, copy, NOW, NOW.plus(Duration.ofDays(3))));

    Loan loan =
        loanRepository.saveAndFlush(Loan.fromReservation(reservation, librarian, NOW, DUE_AT));
    entityManager.clear();

    Loan loaded = loanRepository.findById(loan.getId()).orElseThrow();
    Reservation linkedReservation = Objects.requireNonNull(loaded.getReservation());
    assertThat(linkedReservation.getId()).isEqualTo(reservation.getId());
    assertThat(loaded.getReader().getId()).isEqualTo(reader.getId());
    assertThat(loaded.getBookCopy().getId()).isEqualTo(copy.getId());
  }

  private AppUser persistReader() {
    return entityManager.persist(AppUser.newReader("R-0000001", "Anna", "Nowak", BIRTH_DATE, NOW));
  }

  private AppUser persistLibrarian() {
    return entityManager.persist(
        AppUser.newLibrarian(
            "L-0000001",
            "Jan",
            "Kowalski",
            BIRTH_DATE,
            "jan.kowalski@example.com",
            "not-a-real-password-hash",
            NOW));
  }

  private BookCopy persistBookCopy() {
    Book book =
        entityManager.persist(
            new Book("The Hobbit", "J. R. R. Tolkien", null, null, null, null, NOW));
    return entityManager.persist(new BookCopy(book, "00000001", null, null, NOW));
  }
}
