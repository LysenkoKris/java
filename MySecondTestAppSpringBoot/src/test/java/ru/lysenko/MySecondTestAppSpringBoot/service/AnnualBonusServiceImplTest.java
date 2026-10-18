package ru.lysenko.MySecondTestAppSpringBoot.service;

import org.junit.jupiter.api.Test;
import ru.lysenko.MySecondTestAppSpringBoot.model.Positions;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class AnnualBonusServiceImplTest {

    @Test
    void calculate() {

        // given
        Positions position = Positions.HR;
        double bonus = 2.0;
        int workDays = 243;
        double salary = 100000.00;

        // when
        double result = new AnnualBonusServiceImpl().calculate(position, salary, bonus, workDays);

        // then
        double expected = 360493.8271604938;
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void calculateQuarterlyForManager() {

        // given
        Positions position = Positions.TL;
        double bonus = 2.0;
        int workDays = 243;
        double salary = 100000.00;

        // when
        double result = new AnnualBonusServiceImpl().calculateQuarterly(position, salary, bonus, workDays);

        // then
        double expected = 195267.48971193415;
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void calculateQuarterlyForNotManager() {

        // given
        Positions position = Positions.DEV;
        double bonus = 2.0;
        int workDays = 243;
        double salary = 100000.00;

        // when, then
        assertThatThrownBy(() -> new AnnualBonusServiceImpl().calculateQuarterly(position, salary, bonus, workDays))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("только управленцам");
    }

    @Test
    void getDaysInLeapYear() {
        AnnualBonusServiceImpl service = new AnnualBonusServiceImpl();

        assertThat(service.getDaysInYear(2024)).isEqualTo(366);
        assertThat(service.getDaysInYear(2000)).isEqualTo(366);
    }

    @Test
    void getDaysInNotLeapYear() {
        AnnualBonusServiceImpl service = new AnnualBonusServiceImpl();

        assertThat(service.getDaysInYear(2026)).isEqualTo(365);
        assertThat(service.getDaysInYear(1900)).isEqualTo(365);
    }
}
