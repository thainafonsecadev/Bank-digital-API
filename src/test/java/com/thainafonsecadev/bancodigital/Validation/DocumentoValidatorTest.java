package com.thainafonsecadev.bancodigital.Validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentoValidatorTest {

    @Test
    void acceptsValidCpfAndCnpj() {
        assertTrue(DocumentoValidator.isValid("529.982.247-25"));
        assertTrue(DocumentoValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    void rejectsInvalidAndRepeatedDocuments() {
        assertFalse(DocumentoValidator.isValid("529.982.247-24"));
        assertFalse(DocumentoValidator.isValid("111.111.111-11"));
        assertFalse(DocumentoValidator.isValid("123"));
        assertFalse(DocumentoValidator.isValid(null));
    }
}
