package fr.episen.gacha.Entities;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rates {

    @Column(nullable = false)
    private BigDecimal rate1;

    @Column(nullable = false)
    private BigDecimal rate2;

    @Column(nullable = false)
    private BigDecimal rate3;

    @Column(nullable = false)
    private BigDecimal rate4;

    @Column(nullable = false)
    private BigDecimal rate5;

    public static Rates of(
            String rate1,
            String rate2,
            String rate3,
            String rate4,
            String rate5) {

        return new Rates(
            new BigDecimal(rate1),
            new BigDecimal(rate2),
            new BigDecimal(rate3),
            new BigDecimal(rate4),
            new BigDecimal(rate5)
        );
    }

    @AssertTrue
    public boolean isValidSum() {
        return rate1
                .add(rate2)
                .add(rate3)
                .add(rate4)
                .add(rate5)
                .compareTo(BigDecimal.ONE) == 0;
    }
}
