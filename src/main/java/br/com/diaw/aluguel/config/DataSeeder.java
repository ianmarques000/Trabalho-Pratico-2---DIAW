package br.com.diaw.aluguel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import br.com.diaw.aluguel.model.Banco;
import br.com.diaw.aluguel.model.Empresa;
import br.com.diaw.aluguel.repository.UsuarioRepository;

@Component
@Order(1)
@ConditionalOnProperty(name = "app.seed.agentes", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public DataSeeder(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repo.findByEmail("banco@exemplo.com").isEmpty()) {
            Banco b = new Banco();
            b.setNome("Banco Exemplo S.A.");
            b.setEmail("banco@exemplo.com");
            b.setSenha(encoder.encode("123456"));
            b.setCnpj("11222333000181");
            b.setEndereco("Av. Afonso Pena, 1000 - Belo Horizonte/MG");
            b.setCodigoBanco("999");
            repo.save(b);
            System.out.println("Agente criado: banco@exemplo.com / 123456");
        }
        if (repo.findByEmail("empresa@exemplo.com").isEmpty()) {
            Empresa e = new Empresa();
            e.setNome("Locadora Exemplo Ltda.");
            e.setEmail("empresa@exemplo.com");
            e.setSenha(encoder.encode("123456"));
            e.setCnpj("45723174000110");
            e.setEndereco("Rua da Bahia, 500 - Belo Horizonte/MG");
            e.setRamoAtividade("Locação de veículos");
            repo.save(e);
            System.out.println("Agente criado: empresa@exemplo.com / 123456");
        }
    }
}
