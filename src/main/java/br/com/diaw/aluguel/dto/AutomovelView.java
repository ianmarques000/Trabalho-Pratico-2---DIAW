package br.com.diaw.aluguel.dto;

import br.com.diaw.aluguel.model.Automovel;
import br.com.diaw.aluguel.model.Usuario;

public class AutomovelView {

    private final Automovel automovel;
    private final Usuario proprietario;
    private final boolean podeEditar;

    public AutomovelView(Automovel automovel, Usuario proprietario, boolean podeEditar) {
        this.automovel = automovel;
        this.proprietario = proprietario;
        this.podeEditar = podeEditar;
    }

    public Automovel getAutomovel() { return automovel; }
    public boolean isPodeEditar() { return podeEditar; }

    public String getProprietarioNome() {
        return proprietario == null ? "(proprietário removido)" : proprietario.getNome();
    }

    public String getProprietarioTipo() {
        return proprietario == null ? "-" : proprietario.getTipo();
    }
}
