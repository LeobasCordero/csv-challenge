package com.challenge.csv.features.validator.service.impl;

import com.challenge.csv.features.validator.chain.BusinessConstraintValidator;
import com.challenge.csv.features.validator.chain.DataTypeValidator;
import com.challenge.csv.features.validator.chain.FieldCountValidator;
import com.challenge.csv.features.validator.chain.ValidationHandler;
import com.challenge.csv.features.validator.chain.ValidationResult;
import com.challenge.csv.features.validator.service.ValidationService;
import org.springframework.stereotype.Service;

/**
 * Implementation of ValidationService linking Chain of Responsibility handlers.
 */
@Service
public class ValidationServiceImpl implements ValidationService {

    private final ValidationHandler chainHead;

    public ValidationServiceImpl() {
        ValidationHandler fieldCount = new FieldCountValidator();
        ValidationHandler dataType = new DataTypeValidator();
        ValidationHandler businessConstraint = new BusinessConstraintValidator();

        fieldCount.linkWith(dataType).linkWith(businessConstraint);
        this.chainHead = fieldCount;
    }

    @Override
    public ValidationResult validateRow(String rawLine) {
        if (rawLine == null || rawLine.isBlank()) {
            return ValidationResult.invalid("Empty or blank line");
        }
        String[] tokens = rawLine.split(",");
        return chainHead.validate(rawLine, tokens);
    }
}
