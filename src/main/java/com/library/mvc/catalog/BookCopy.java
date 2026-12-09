package com.library.mvc.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "book_copy")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookCopy {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @SuppressWarnings("NullAway.Init")
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "book_id")
  private Book book;

  private String inventoryNumber;

  @Enumerated(EnumType.STRING)
  private BookCopyStatus status;

  private Instant statusChangedAt;
  private @Nullable String conditionNotes;
  private @Nullable BigDecimal replacementPrice;
  private Instant createdAt;
  @Version private int version;

  public BookCopy(
      Book book,
      String inventoryNumber,
      @Nullable String conditionNotes,
      @Nullable BigDecimal replacementPrice,
      Instant createdAt) {
    this.book = book;
    this.inventoryNumber = inventoryNumber;
    this.status = BookCopyStatus.AVAILABLE;
    this.statusChangedAt = createdAt;
    this.conditionNotes = conditionNotes;
    this.replacementPrice = replacementPrice;
    this.createdAt = createdAt;
  }
}
