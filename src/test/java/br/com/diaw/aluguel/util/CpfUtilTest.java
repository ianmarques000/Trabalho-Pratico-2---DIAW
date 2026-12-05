package br.com.diaw.aluguel.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CpfUtilTest {

    @Test
    void aceitaCpfValidoComOuSemMascara() {
        assertTrue(CpfUtil.valido("529.982.247-25"));
        assertTrue(CpfUtil.valido("52998224725"));
    }

    @Test
    void rejeitaCpfInvalido() {
        assertFalse(CpfUtil.valido("529.982.247-24"));
        assertFalse(CpfUtil.valido("11111111111"));
        assertFalse(CpfUtil.valido("123"));
        assertFalse(CpfUtil.valido(null));
    }

    @Test
    void formataCpf() {
        assertEquals("529.982.247-25", CpfUtil.formatar("52998224725"));
    }
}
