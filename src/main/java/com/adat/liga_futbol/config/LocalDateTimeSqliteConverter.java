package com.adat.liga_futbol.config;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LocalDateTimeSqliteConverter implements AttributeConverter<LocalDateTime, String> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String convertToDatabaseColumn(LocalDateTime attribute) {
        return (attribute == null) ? null : attribute.format(FORMATTER);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) return null;
        // Soporta tanto formato con espacio ("2025-08-24 20:00:00") como ISO con 'T'
        String normalizado = dbData.replace("T", " ");
        if (normalizado.length() > 19) {
            normalizado = normalizado.substring(0, 19);
        }
        return LocalDateTime.parse(normalizado, FORMATTER);
    }
}