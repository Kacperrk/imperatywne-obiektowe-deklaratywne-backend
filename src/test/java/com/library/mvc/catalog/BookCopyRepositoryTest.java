package com.library.mvc.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.mvc.TestcontainersConfiguration;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class BookCopyRepositoryTest {

  private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

  @Autowired private BookCopyRepository bookCopyRepository;
  @Autowired private TestEntityManager entityManager;

  @Test
  void savesAndLoadsAvailableBookCopy() {
    Book book = persistBook();

    BookCopy copy =
        bookCopyRepository.saveAndFlush(
            new BookCopy(book, "00000001", "Torn dust jacket.", new BigDecimal("59.99"), NOW));
    entityManager.clear();

    BookCopy loaded = bookCopyRepository.findById(copy.getId()).orElseThrow();
    assertThat(loaded.getBook().getId()).isEqualTo(book.getId());
    assertThat(loaded.getInventoryNumber()).isEqualTo("00000001");
    assertThat(loaded.getStatus()).isEqualTo(BookCopyStatus.AVAILABLE);
    assertThat(loaded.getStatusChangedAt()).isEqualTo(NOW);
    assertThat(loaded.getConditionNotes()).isEqualTo("Torn dust jacket.");
    assertThat(loaded.getReplacementPrice()).isEqualByComparingTo("59.99");
    assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
    assertThat(loaded.getVersion()).isZero();
  }

  @Test
  void savesAndLoadsBookCopyWithoutOptionalFields() {
    Book book = persistBook();

    BookCopy copy =
        bookCopyRepository.saveAndFlush(new BookCopy(book, "00000002", null, null, NOW));
    entityManager.clear();

    BookCopy loaded = bookCopyRepository.findById(copy.getId()).orElseThrow();
    assertThat(loaded.getConditionNotes()).isNull();
    assertThat(loaded.getReplacementPrice()).isNull();
  }

  private Book persistBook() {
    return entityManager.persist(
        new Book("The Hobbit", "J. R. R. Tolkien", null, null, null, null, NOW));
  }
}
