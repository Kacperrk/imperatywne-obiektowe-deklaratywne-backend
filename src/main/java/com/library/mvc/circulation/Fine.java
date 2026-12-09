package com.library.mvc.circulation;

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
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "fine")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Fine {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @SuppressWarnings("NullAway.Init")
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "loan_id")
  private Loan loan;

  @Enumerated(EnumType.STRING)
  private FineType type;

  private @Nullable Integer daysOverdue;
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  private FineStatus status;

  private Instant createdAt;
  private @Nullable Instant paidAt;

  @Enumerated(EnumType.STRING)
  private @Nullable PaymentMethod paymentMethod;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "collected_by_id")
  private @Nullable AppUser collectedBy;

  @Version private int version;

  private Fine(
      Loan loan,
      FineType type,
      @Nullable Integer daysOverdue,
      BigDecimal amount,
      Instant createdAt) {
    this.loan = loan;
    this.type = type;
    this.daysOverdue = daysOverdue;
    this.amount = amount;
    this.status = FineStatus.UNPAID;
    this.createdAt = createdAt;
  }

  // One factory per type: days_overdue is required for OVERDUE and forbidden for the other types.
  public static Fine overdue(Loan loan, int daysOverdue, BigDecimal amount, Instant createdAt) {
    return new Fine(loan, FineType.OVERDUE, daysOverdue, amount, createdAt);
  }

  public static Fine damage(Loan loan, BigDecimal amount, Instant createdAt) {
    return new Fine(loan, FineType.DAMAGE, null, amount, createdAt);
  }

  public static Fine loss(Loan loan, BigDecimal amount, Instant createdAt) {
    return new Fine(loan, FineType.LOSS, null, amount, createdAt);
  }
}
