package com.sqllab.service.evaluation;

import com.sqllab.entity.McqOption;

import java.math.BigDecimal;
import java.util.List;

public class McqEvaluator {

    public static BigDecimal evaluate(Long selectedOptionId, List<McqOption> options, BigDecimal maxMarks) {
        if (selectedOptionId == null || options == null || options.isEmpty()) {
            return BigDecimal.ZERO;
        }

        for (McqOption option : options) {
            if (option.getOptionId().equals(selectedOptionId) && Boolean.TRUE.equals(option.getIsCorrect())) {
                return maxMarks;
            }
        }
        return BigDecimal.ZERO;
    }
}
