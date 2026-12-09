package com.library.mvc.settings;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "system_settings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SystemSettings {

  // Id of the only settings row; the database allows no other.
  public static final int ID = 1;

  // Not generated: V1 inserts the only row, and the application only loads and updates it.
  @Id private int id;
  @Setter private int loanPeriodDays;
  @Setter private int maxLoanCount;
  @Setter private int reservationPeriodDays;
  @Setter private int borrowingBlockDaysAfterOverdue;
  @Setter private BigDecimal overdueFinePerDay;
  @Setter private int lostAfterOverdueDays;
  @Setter private BigDecimal defaultReplacementFee;
  @Setter private int reminderDaysBeforeDue;
  @Version private int version;
}
