package com.library.mvc.circulation;

import com.library.mvc.catalog.BookCopy;
import com.library.mvc.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "loan")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Loan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @SuppressWarnings("NullAway.Init")
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "reader_id")
  private AppUser reader;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "book_copy_id")
  private BookCopy bookCopy;

  // One-to-one: reservation_id is unique, so a reservation is fulfilled by at most one loan.
  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reservation_id")
  private @Nullable Reservation reservation;

  @Enumerated(EnumType.STRING)
  private LoanStatus status;

  private Instant loanedAt;
  private Instant dueAt;
  private @Nullable Instant closedAt;

  @Enumerated(EnumType.STRING)
  private @Nullable ReturnCondition returnCondition;

  private @Nullable Instant reminderSentAt;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "issued_by_id")
  private AppUser issuedBy;

  // Null for a closed loan means the system closed it (automatic LOST).
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "closed_by_id")
  private @Nullable AppUser closedBy;

  @Version private int version;

  private Loan(
      AppUser reader,
      BookCopy bookCopy,
      @Nullable Reservation reservation,
      AppUser issuedBy,
      Instant loanedAt,
      Instant dueAt) {
    this.reader = reader;
    this.bookCopy = bookCopy;
    this.reservation = reservation;
    this.status = LoanStatus.ACTIVE;
    this.loanedAt = loanedAt;
    this.dueAt = dueAt;
    this.issuedBy = issuedBy;
  }

  public static Loan fromShelf(
      AppUser reader, BookCopy bookCopy, AppUser issuedBy, Instant loanedAt, Instant dueAt) {
    return new Loan(reader, bookCopy, null, issuedBy, loanedAt, dueAt);
  }

  // Reader and copy come from the reservation, so the loan always matches it
  // (loan_reservation_fk). Marking the reservation FULFILLED is a separate step, not a hidden side
  // effect of this factory.
  public static Loan fromReservation(
      Reservation reservation, AppUser issuedBy, Instant loanedAt, Instant dueAt) {
    return new Loan(
        reservation.getReader(), reservation.getBookCopy(), reservation, issuedBy, loanedAt, dueAt);
  }
}
