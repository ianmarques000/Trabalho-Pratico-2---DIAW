package br.com.diaw.aluguel.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.com.diaw.aluguel.model.Automovel;
import br.com.diaw.aluguel.model.AvaliacaoFinanceira;
import br.com.diaw.aluguel.model.Cliente;
import br.com.diaw.aluguel.model.ContratoCredito;
import br.com.diaw.aluguel.model.Parecer;
import br.com.diaw.aluguel.model.PedidoAluguel;
import br.com.diaw.aluguel.model.Rendimento;
import br.com.diaw.aluguel.model.SituacaoCredito;
import br.com.diaw.aluguel.model.StatusPedido;
import br.com.diaw.aluguel.model.Usuario;
import br.com.diaw.aluguel.repository.AutomovelRepository;
import br.com.diaw.aluguel.repository.PedidoRepository;
import br.com.diaw.aluguel.repository.UsuarioRepository;

@Component
@Order(2)
@ConditionalOnProperty(name = "app.seed.exemplos", havingValue = "true")
public class DataSeederExemplos implements ApplicationRunner {

    private static final List<String> CPFS_EXEMPLO = List.of("52998224725", "11144477735");
    private static final List<String> PLACAS_EXEMPLO = List.of("ABC1D23", "DEF2E34", "GHI3F45", "JKL4G56");

    private final UsuarioRepository usuarios;
    private final AutomovelRepository automoveis;
    private final PedidoRepository pedidos;
    private final PasswordEncoder encoder;

    public DataSeederExemplos(UsuarioRepository usuarios, AutomovelRepository automoveis,
                              PedidoRepository pedidos, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.automoveis = automoveis;
        this.pedidos = pedidos;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.findByEmail("cliente1@exemplo.com").isPresent()) {
            return;
        }
        boolean cpfEmUso = usuarios.findAll().stream()
            .anyMatch(u -> u instanceof Cliente c && CPFS_EXEMPLO.contains(c.getCpf()));
        boolean placaEmUso = PLACAS_EXEMPLO.stream().anyMatch(pl -> automoveis.findByPlaca(pl).isPresent());
        if (cpfEmUso || placaEmUso) {
            System.out.println("Dados de exemplo ignorados: já existem clientes ou automóveis com os "
                + "CPFs/placas de exemplo no banco.");
            return;
        }
        Usuario banco = usuarios.findByEmail("banco@exemplo.com").orElse(null);
        Usuario empresa = usuarios.findByEmail("empresa@exemplo.com").orElse(null);
        if (banco == null || empresa == null) {
            System.out.println("Dados de exemplo ignorados: os agentes de teste não existem "
                + "(ligue app.seed.agentes=true).");
            return;
        }

        Cliente ana = cliente("Ana Souza", "cliente1@exemplo.com", "52998224725", "MG-11.111.111",
            "Rua das Flores, 100 - Belo Horizonte/MG", "Engenheira",
            new Rendimento("Construtora Alfa", new BigDecimal("8500.00")),
            new Rendimento("Consultoria Beta", new BigDecimal("2000.00")));
        Cliente bruno = cliente("Bruno Lima", "cliente2@exemplo.com", "11144477735", "MG-22.222.222",
            "Av. Brasil, 200 - Contagem/MG", "Professor",
            new Rendimento("Escola Gama", new BigDecimal("4200.00")));

        Automovel civic = carro("Honda", "Civic", 2022, "ABC1D23", "MAT-0001", empresa.getId());
        Automovel onix = carro("Chevrolet", "Onix", 2021, "DEF2E34", "MAT-0002", empresa.getId());
        Automovel hb20 = carro("Hyundai", "HB20", 2023, "GHI3F45", "MAT-0003", banco.getId());
        Automovel gol = carro("Volkswagen", "Gol", 2019, "JKL4G56", "MAT-0004", ana.getId());

        LocalDate hoje = LocalDate.now();

        PedidoAluguel p1 = pedido(ana, civic, hoje.plusDays(10), hoje.plusDays(17), 1);

        PedidoAluguel p2 = pedido(bruno, onix, hoje.plusDays(5), hoje.plusDays(8), 2);

        PedidoAluguel p3 = pedido(bruno, hb20, hoje.plusDays(20), hoje.plusDays(30), 3);
        avaliar(p3, empresa, Parecer.APROVADO, "Renda compatível com o valor do aluguel.");

        PedidoAluguel p4 = pedido(bruno, civic, hoje.plusDays(40), hoje.plusDays(60), 4);
        avaliar(p4, empresa, Parecer.REPROVADO, "Renda comprovada insuficiente para o período.");

        PedidoAluguel p5 = pedido(ana, hb20, hoje.plusDays(3), hoje.plusDays(33), 5);
        avaliar(p5, banco, Parecer.APROVADO, "Aprovado com financiamento.");
        p5.setContrato(new ContratoCredito(banco.getId(), banco.getNome(),
            new BigDecimal("12000.00"), 12, SituacaoCredito.ATIVO));
        p5.alterarStatus(StatusPedido.CONTRATO_EM_EXECUCAO);

        pedidos.saveAll(List.of(p1, p2, p3, p4, p5));
        System.out.println("Dados de exemplo criados: cliente1@exemplo.com e cliente2@exemplo.com (senha 123456).");
    }

    private Cliente cliente(String nome, String email, String cpf, String rg, String endereco,
                            String profissao, Rendimento... rendimentos) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setEmail(email);
        c.setSenha(encoder.encode("123456"));
        c.setCpf(cpf);
        c.setRg(rg);
        c.setEndereco(endereco);
        c.setProfissao(profissao);
        c.setRendimentos(List.of(rendimentos));
        return (Cliente) usuarios.save(c);
    }

    private Automovel carro(String marca, String modelo, int ano, String placa, String matricula,
                            String proprietarioId) {
        Automovel a = new Automovel();
        a.setMarca(marca);
        a.setModelo(modelo);
        a.setAno(ano);
        a.setPlaca(placa);
        a.setMatricula(matricula);
        a.setProprietarioId(proprietarioId);
        return automoveis.save(a);
    }

    private PedidoAluguel pedido(Cliente cliente, Automovel automovel, LocalDate inicio, LocalDate fim,
                                 int diasAtras) {
        PedidoAluguel p = new PedidoAluguel();
        p.setClienteId(cliente.getId());
        p.setAutomovelId(automovel.getId());
        p.setDataInicio(inicio);
        p.setDataFim(fim);
        p.setDataCriacao(LocalDateTime.now().minusDays(diasAtras));
        return p;
    }

    private void avaliar(PedidoAluguel p, Usuario agente, Parecer parecer, String observacao) {
        p.setAvaliacao(new AvaliacaoFinanceira(agente.getId(), agente.getNome(),
            LocalDateTime.now().minusHours(2), parecer, observacao));
        p.alterarStatus(parecer == Parecer.APROVADO ? StatusPedido.APROVADO : StatusPedido.REPROVADO);
    }
}
