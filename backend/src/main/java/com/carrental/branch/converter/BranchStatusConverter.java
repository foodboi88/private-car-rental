package com.carrental.branch.converter;

import com.carrental.branch.entity.BranchStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BranchStatusConverter implements AttributeConverter<BranchStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(BranchStatus attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getCode();
    }

    @Override
    public BranchStatus convertToEntityAttribute(Integer dbData) {
        if (dbData == null) {
            return null;
        }
        return BranchStatus.fromCode(dbData);
    }
}
