package com.eshop.eshopdatawarehouse.infra;

import com.eshop.eshopdatawarehouse.domain.*;
import com.eshop.eshopdatawarehouse.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("!test")
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    public DataLoader(CategoriaRepository categoriaRepository,
                      ProdutoRepository produtoRepository,
                      ClienteRepository clienteRepository,
                      PedidoRepository pedidoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    public void run(String... args) {
        if (clienteRepository.count() > 0) {
            System.out.println("=== DataLoader: dados já existem, pulando carga ===");
            return;
        }

        // --- Categorias ---
        Categoria eletronicos = categoriaRepository.save(new Categoria("Eletrônicos", "Dispositivos e gadgets tecnológicos"));
        Categoria roupas      = categoriaRepository.save(new Categoria("Roupas", "Vestuário masculino e feminino"));
        Categoria alimentos   = categoriaRepository.save(new Categoria("Alimentos", "Produtos alimentícios e bebidas"));

        // --- Produtos ---
        Produto notebook   = produtoRepository.save(new Produto("Notebook Lenovo",  "Notebook i5 8GB RAM",        new BigDecimal("2999.90"), 15, eletronicos));
        Produto smartphone = produtoRepository.save(new Produto("Smartphone Samsung","Tela 6.5\" 128GB",           new BigDecimal("1499.00"), 30, eletronicos));
        Produto camiseta   = produtoRepository.save(new Produto("Camiseta Básica",  "100% algodão, várias cores", new BigDecimal("49.90"),   100, roupas));
        Produto calca      = produtoRepository.save(new Produto("Calça Jeans",      "Corte slim fit",             new BigDecimal("129.90"),  50, roupas));
        Produto cafe       = produtoRepository.save(new Produto("Café Premium 500g","Torrado e moído",            new BigDecimal("29.90"),   200, alimentos));
        Produto chocolate  = produtoRepository.save(new Produto("Chocolate 70%",    "Amargo, tablete 200g",       new BigDecimal("12.50"),   150, alimentos));

        // --- Clientes ---
        Cliente ana    = clienteRepository.save(new Cliente("Ana Silva",    "ana@email.com",    LocalDate.of(2023, 3, 10)));
        Cliente pedro  = clienteRepository.save(new Cliente("Pedro Costa",  "pedro@email.com",  LocalDate.of(2023, 7, 22)));
        Cliente maria  = clienteRepository.save(new Cliente("Maria Souza",  "maria@email.com",  LocalDate.of(2024, 1, 5)));
        Cliente joao   = clienteRepository.save(new Cliente("João Pereira", "joao@email.com",   LocalDate.of(2024, 6, 18)));

        // --- Pedidos ---

        // Pedido 1 — Ana, jan/2024, FINALIZADO
        Pedido p1 = criarPedido(ana, LocalDateTime.of(2024, 1, 15, 10, 30), StatusPedido.FINALIZADO);
        p1.adicionarItem(new ItemPedido(notebook, 1, notebook.getPreco()));
        p1.adicionarItem(new ItemPedido(cafe, 2, cafe.getPreco()));
        p1.setValorTotal(p1.calcularTotal());
        pedidoRepository.save(p1);

        // Pedido 2 — Pedro, mar/2024, FINALIZADO
        Pedido p2 = criarPedido(pedro, LocalDateTime.of(2024, 3, 8, 14, 0), StatusPedido.FINALIZADO);
        p2.adicionarItem(new ItemPedido(camiseta, 3, camiseta.getPreco()));
        p2.adicionarItem(new ItemPedido(calca, 1, calca.getPreco()));
        p2.setValorTotal(p2.calcularTotal());
        pedidoRepository.save(p2);

        // Pedido 3 — Maria, mai/2024, FINALIZADO
        Pedido p3 = criarPedido(maria, LocalDateTime.of(2024, 5, 20, 9, 15), StatusPedido.FINALIZADO);
        p3.adicionarItem(new ItemPedido(smartphone, 1, smartphone.getPreco()));
        p3.adicionarItem(new ItemPedido(chocolate, 4, chocolate.getPreco()));
        p3.setValorTotal(p3.calcularTotal());
        pedidoRepository.save(p3);

        // Pedido 4 — João, ago/2024, CANCELADO
        Pedido p4 = criarPedido(joao, LocalDateTime.of(2024, 8, 3, 16, 45), StatusPedido.CANCELADO);
        p4.adicionarItem(new ItemPedido(notebook, 1, notebook.getPreco()));
        p4.setValorTotal(p4.calcularTotal());
        pedidoRepository.save(p4);

        // Pedido 5 — Ana, out/2024, FINALIZADO
        Pedido p5 = criarPedido(ana, LocalDateTime.of(2024, 10, 11, 11, 0), StatusPedido.FINALIZADO);
        p5.adicionarItem(new ItemPedido(camiseta, 2, camiseta.getPreco()));
        p5.adicionarItem(new ItemPedido(cafe, 3, cafe.getPreco()));
        p5.adicionarItem(new ItemPedido(chocolate, 5, chocolate.getPreco()));
        p5.setValorTotal(p5.calcularTotal());
        pedidoRepository.save(p5);

        // Pedido 6 — Pedro, jan/2025, FINALIZADO
        Pedido p6 = criarPedido(pedro, LocalDateTime.of(2025, 1, 7, 13, 20), StatusPedido.FINALIZADO);
        p6.adicionarItem(new ItemPedido(smartphone, 1, smartphone.getPreco()));
        p6.adicionarItem(new ItemPedido(calca, 2, calca.getPreco()));
        p6.setValorTotal(p6.calcularTotal());
        pedidoRepository.save(p6);

        // Pedido 7 — Maria, mar/2025, ABERTO
        Pedido p7 = criarPedido(maria, LocalDateTime.of(2025, 3, 15, 8, 0), StatusPedido.ABERTO);
        p7.adicionarItem(new ItemPedido(cafe, 1, cafe.getPreco()));
        p7.adicionarItem(new ItemPedido(chocolate, 2, chocolate.getPreco()));
        p7.setValorTotal(p7.calcularTotal());
        pedidoRepository.save(p7);

        // Pedido 8 — João, mai/2025, ABERTO
        Pedido p8 = criarPedido(joao, LocalDateTime.of(2025, 5, 2, 17, 30), StatusPedido.ABERTO);
        p8.adicionarItem(new ItemPedido(notebook, 1, notebook.getPreco()));
        p8.adicionarItem(new ItemPedido(camiseta, 1, camiseta.getPreco()));
        p8.setValorTotal(p8.calcularTotal());
        pedidoRepository.save(p8);

        System.out.println("=== DataLoader: banco populado com sucesso ===");
        System.out.println("Categorias: " + categoriaRepository.count());
        System.out.println("Produtos:   " + produtoRepository.count());
        System.out.println("Clientes:   " + clienteRepository.count());
        System.out.println("Pedidos:    " + pedidoRepository.count());
    }

    private Pedido criarPedido(Cliente cliente, LocalDateTime data, StatusPedido status) {
        Pedido pedido = new Pedido(cliente);
        pedido.setDataPedido(data);
        pedido.setStatus(status);
        return pedido;
    }
}
