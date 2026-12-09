package com.library.mvc.circulation;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.mvc.TestcontainersConfiguration;
import com.library.mvc.catalog.Book;
import com.library.mvc.catalog.BookCopy;
import com.library.mvc.user.AppUser;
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
class ReservationRepositoryTest {

  private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
  private static final Instant EXPIRES_AT = NOW.plus(Duration.ofDays(3));

  @Autowired private ReservationRepository reservationRepository;
  @Autowired private TestEntityManager entityManager;

  @Test
  void savesAndLoadsActiveReservation() {
    AppUser reader = persistReader();
    BookCopy copy = persistBookCopy();

    Reservation reservation =
        reservationRepository.saveAndFlush(new Reservation(reader, copy, NOW, EXPIRES_AT));
    entityManager.clear();

    Reservation loaded = reservationRepository.findById(reservation.getId()).orElseThrow();
    assertThat(loaded.getReader().getId()).isEqualTo(reader.getId());
    assertThat(loaded.getBookCopy().getId()).isEqualTo(copy.getId());
    assertThat(loaded.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
    assertThat(loaded.getExpiresAt()).isEqualTo(EXPIRES_AT);
    assertThat(loaded.getVersion()).isZero();
  }

  private AppUser persistReader() {
    return entityManager.persist(
        AppUser.newReader("R-0000001", "Anna", "Nowak", LocalDate.of(1990, 5, 17), NOW));
  }

  private BookCopy persistBookCopy() {
    Book book =
        entityManager.persist(
            new Book("The Hobbit", "J. R. R. Tolkien", null, null, null, null, NOW));
    return entityManager.persist(new BookCopy(book, "00000001", null, null, NOW));
  }
}
