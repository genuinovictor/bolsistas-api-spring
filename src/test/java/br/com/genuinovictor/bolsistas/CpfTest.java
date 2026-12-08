package br.com.genuinovictor.bolsistas;

import br.com.genuinovictor.bolsistas.comum.Cpf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CpfTest {

    @ParameterizedTest
    @ValueSource(strings = {"529.982.247-25", "52998224725", "111.444.777-35"})
    void aceitaCpfsValidos(String cpf) {
        assertThat(Cpf.valido(cpf)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"529.982.247-24", "11111111111", "123", "", "abcdefghijk"})
    void rejeitaCpfsInvalidos(String cpf) {
        assertThat(Cpf.valido(cpf)).isFalse();
    }

    @Test
    void mascaraSegueLgpd() {
        assertThat(Cpf.mascarar("52998224725")).isEqualTo("***.982.247-**");
    }
}
