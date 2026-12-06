package br.com.diaw.aluguel.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CnpjUtilTest {

    @Test
    void aceitaCnpjValidoComOuSemMascara() {
        assertTrue(CnpjUtil.valido("11222333000181"));
        assertTrue(CnpjUtil.valido("11.222.333/0001-81"));
        assertTrue(CnpjUtil.valido("45723174000110"));
    }

    @Test
    void recusaCnpjInvalido() {
        assertFalse(CnpjUtil.valido("11222333000182"));
        assertFalse(CnpjUtil.valido("00000000000000"));
        assertFalse(CnpjUtil.valido("123"));
        assertFalse(CnpjUtil.valido(null));
    }

    @Test
    void formataCnpj() {
        assertEquals("11.222.333/0001-81", CnpjUtil.formatar("11222333000181"));
    }
}
