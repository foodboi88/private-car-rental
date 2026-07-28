package com.carrental.auth.converter;

import com.carrental.auth.entity.PlanTier;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PlanTierConverter implements AttributeConverter<PlanTier, Integer> {

    @Override
    public Integer convertToDatabaseColumn(PlanTier attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getCode();
    }

    @Override
    public PlanTier convertToEntityAttribute(Integer dbData) {
        if (dbData == null) {
            return null;
        }
        return PlanTier.fromCode(dbData);
    }
}
