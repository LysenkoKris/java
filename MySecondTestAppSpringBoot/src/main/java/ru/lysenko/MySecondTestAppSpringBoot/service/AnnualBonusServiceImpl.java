package ru.lysenko.MySecondTestAppSpringBoot.service;

import org.springframework.stereotype.Service;
import ru.lysenko.MySecondTestAppSpringBoot.model.Positions;

import java.time.Year;

@Service
public class AnnualBonusServiceImpl implements AnnualBonusService {

    @Override
    public double calculate(Positions positions, double salary, double bonus, int workDays) {
        int daysInYear = getDaysInYear(Year.now().getValue());
        return salary * bonus * daysInYear * positions.getPositionCoefficient() / workDays;
    }

    @Override
    public double calculateQuarterly(Positions positions, double salary, double bonus, int workDays) {
        if (!positions.isManager()) {
            throw new IllegalArgumentException("Квартальная премия положена только управленцам, позиция "
                    + positions + " не является управленческой");
        }
        return calculate(positions, salary, bonus, workDays) / 4;
    }

    public int getDaysInYear(int year) {
        boolean isLeapYear = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
        return isLeapYear ? 366 : 365;
    }
}
