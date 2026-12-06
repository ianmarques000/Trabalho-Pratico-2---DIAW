package br.com.diaw.aluguel.dto;

import br.com.diaw.aluguel.model.PedidoAluguel;

public class PedidoForm {

    private String automovelId;
    private String dataInicio;
    private String dataFim;

    public static PedidoForm de(PedidoAluguel p) {
        PedidoForm f = new PedidoForm();
        f.automovelId = p.getAutomovelId();
        f.dataInicio = p.getDataInicio() == null ? "" : p.getDataInicio().toString();
        f.dataFim = p.getDataFim() == null ? "" : p.getDataFim().toString();
        return f;
    }

    public String getAutomovelId() { return automovelId; }
    public void setAutomovelId(String automovelId) { this.automovelId = automovelId; }
    public String getDataInicio() { return dataInicio; }
    public void setDataInicio(String dataInicio) { this.dataInicio = dataInicio; }
    public String getDataFim() { return dataFim; }
    public void setDataFim(String dataFim) { this.dataFim = dataFim; }
}
