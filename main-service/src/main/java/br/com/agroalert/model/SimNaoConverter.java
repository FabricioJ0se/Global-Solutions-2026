package br.com.agroalert.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converte Boolean (Java) para 'S'/'N' (Oracle), respeitando a constraint
 * CHECK (coluna IN ('S','N')) do schema existente.
 *  true  -> "S"
 *  false -> "N"
 */
@Converter
public class SimNaoConverter implements AttributeConverter<Boolean, String> {

    @Override
    public String convertToDatabaseColumn(Boolean attribute) {
        return (attribute != null && attribute) ? "S" : "N";
    }

    @Override
    public Boolean convertToEntityAttribute(String dbData) {
        return "S".equalsIgnoreCase(dbData);
    }
}