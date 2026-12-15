import java.util.*;

class ErroSistemaException extends Exception {
    public ErroSistemaException(String msg) { super(msg); }
}

interface Pagavel {
    double calcularTotal();
}

record ItemCarrinho(Produto produto, int quantidade) {
    public double subtotal() { return produto.getPreco() * quantidade; }
}

class Cliente {
    private String cpf, nome, email;

    public Cliente(String cpf, String nome, String email) throws ErroSistemaException {
        setCpf(cpf);
        setNome(nome);
        setEmail(email);
    }

    public double getDesconto() { return 0.0; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) throws ErroSistemaException {
        if (cpf == null || !cpf.matches("\\d{11}")) throw new ErroSistemaException("CPF deve ter 11 dígitos.");
        this.cpf = cpf;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) throws ErroSistemaException {
        if (nome == null || nome.isBlank()) throw new ErroSistemaException("Nome inválido.");
        this.nome = nome;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) throws ErroSistemaException {
        if (email == null || !email.contains("@") || !email.contains(".")) throw new ErroSistemaException("E-mail inválido.");
        this.email = email;
    }

    @Override
    public String toString() { return cpf + " - " + nome + " (" + email + ")"; }
}

class ClienteVIP extends Cliente {
    public ClienteVIP(String cpf, String nome, String email) throws ErroSistemaException {
        super(cpf, nome, email);
    }

    @Override
    public double getDesconto() { return 0.10; }

    @Override
    public String toString() { return "[VIP] " + super.toString(); }
}

class Produto {
    private int id, estoque;
    private String nome;
    private double preco;

    public Produto(int id, String nome, double preco, int estoque) throws ErroSistemaException {
        this.id = id;
        setNome(nome);
        setPreco(preco);
        setEstoque(estoque);
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public int getEstoque() { return estoque; }

    public void setNome(String nome) throws ErroSistemaException {
        if (nome == null || nome.isBlank()) throw new ErroSistemaException("Nome inválido.");
        this.nome = nome;
    }

    public void setPreco(double preco) throws ErroSistemaException {
        if (preco <= 0) throw new ErroSistemaException("Preço deve ser maior que zero.");
        this.preco = preco;
    }

    public void setEstoque(int estoque) throws ErroSistemaException {
        if (estoque < 0) throw new ErroSistemaException("Estoque não pode ser negativo.");
        this.estoque = estoque;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s - R$ %.2f (Estoque: %d)", id, nome, preco, estoque);
    }
}

class Pedido implements Pagavel {
    private int numero;
    private Cliente cliente;
    private List<ItemCarrinho> itens;

    public Pedido(int numero, Cliente cliente, List<ItemCarrinho> itens) {
        this.numero = numero;
        this.cliente = cliente;
        this.itens = new ArrayList<>(itens);
    }

    public int getNumero() { return numero; }
    public Cliente getCliente() { return cliente; }

    @Override
    public double calcularTotal() {
        double soma = 0;
        for (ItemCarrinho item : itens) soma += item.subtotal();
        return soma * (1 - cliente.getDesconto());
    }

    @Override
    public String toString() {
        return String.format("Pedido #%d | Cliente: %s | Itens: %d | Total: R$ %.2f",
                numero, cliente.getNome(), itens.size(), calcularTotal());
    }
}

public class Ecommerce {
    private static final Scanner sc = new Scanner(System.in);
    private static final Map<Integer, Produto> produtos = new HashMap<>();
    private static final Map<String, Cliente> clientes = new HashMap<>();
    private static final List<Pedido> pedidos = new ArrayList<>();
    private static final List<ItemCarrinho> carrinho = new ArrayList<>();

    private static int seqProduto = 1;
    private static int seqPedido = 1;

    public static void main(String[] args) {
        carregarDadosIniciais();

        while (true) {
            System.out.println("\n=== E-COMMERCE ===");
            System.out.println("1. Gerenciar Produtos");
            System.out.println("2. Gerenciar Clientes");
            System.out.println("3. Carrinho");
            System.out.println("4. Relatórios");
            System.out.println("0. Sair");
            System.out.print("Opção: ");

            try {
                int op = Integer.parseInt(sc.nextLine());
                switch (op) {
                    case 1 -> menuProdutos();
                    case 2 -> menuClientes();
                    case 3 -> menuCarrinho();
                    case 4 -> menuRelatorios();
                    case 0 -> { System.out.println("Encerrando..."); return; }
                    default -> System.out.println("Opção inválida!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            } catch (ErroSistemaException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void menuProdutos() throws ErroSistemaException {
        System.out.println("\n-- PRODUTOS: [1] Cadastrar [2] Listar [3] Editar [4] Excluir --");
        int op = Integer.parseInt(sc.nextLine());

        switch (op) {
            case 1 -> {
                System.out.print("Nome: ");
                String nome = sc.nextLine();
                System.out.print("Preço: ");
                double preco = Double.parseDouble(sc.nextLine());
                System.out.print("Estoque: ");
                int est = Integer.parseInt(sc.nextLine());
                Produto p = new Produto(seqProduto++, nome, preco, est);
                produtos.put(p.getId(), p);
                System.out.println("Produto cadastrado!");
            }
            case 2 -> {
                if (produtos.isEmpty()) System.out.println("Nenhum produto cadastrado.");
                produtos.values().forEach(System.out::println);
            }
            case 3 -> {
                System.out.print("ID do produto: ");
                Produto p = buscarProduto(Integer.parseInt(sc.nextLine()));
                System.out.print("Novo nome (" + p.getNome() + "): ");
                p.setNome(sc.nextLine());
                System.out.print("Novo preço (" + p.getPreco() + "): ");
                p.setPreco(Double.parseDouble(sc.nextLine()));
                System.out.print("Novo estoque (" + p.getEstoque() + "): ");
                p.setEstoque(Integer.parseInt(sc.nextLine()));
                System.out.println("Produto atualizado!");
            }
            case 4 -> {
                System.out.print("ID para excluir: ");
                int id = Integer.parseInt(sc.nextLine());
                if (produtos.remove(id) == null) throw new ErroSistemaException("Produto não encontrado.");
                System.out.println("Produto removido!");
            }
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void menuClientes() throws ErroSistemaException {
        System.out.println("\n-- CLIENTES: [1] Cadastrar [2] Listar [3] Editar [4] Excluir --");
        int op = Integer.parseInt(sc.nextLine());

        switch (op) {
            case 1 -> {
                System.out.print("CPF (11 números): ");
                String cpf = sc.nextLine();
                if (clientes.containsKey(cpf)) throw new ErroSistemaException("CPF já cadastrado.");
                System.out.print("Nome: ");
                String nome = sc.nextLine();
                System.out.print("E-mail: ");
                String email = sc.nextLine();
                System.out.print("Cliente VIP? (s/n): ");
                boolean vip = sc.nextLine().equalsIgnoreCase("s");

                Cliente c = vip ? new ClienteVIP(cpf, nome, email) : new Cliente(cpf, nome, email);
                clientes.put(cpf, c);
                System.out.println("Cliente cadastrado!");
            }
            case 2 -> {
                if (clientes.isEmpty()) System.out.println("Nenhum cliente cadastrado.");
                clientes.values().forEach(System.out::println);
            }
            case 3 -> {
                System.out.print("CPF do cliente: ");
                Cliente c = buscarCliente(sc.nextLine());
                System.out.print("Novo nome (" + c.getNome() + "): ");
                c.setNome(sc.nextLine());
                System.out.print("Novo e-mail (" + c.getEmail() + "): ");
                c.setEmail(sc.nextLine());
                System.out.println("Cliente atualizado!");
            }
            case 4 -> {
                System.out.print("CPF para excluir: ");
                if (clientes.remove(sc.nextLine()) == null) throw new ErroSistemaException("Cliente não encontrado.");
                System.out.println("Cliente removido!");
            }
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void menuCarrinho() throws ErroSistemaException {
        System.out.println("\n-- CARRINHO: [1] Adicionar Item [2] Ver Carrinho [3] Finalizar Pedido [4] Limpar --");
        int op = Integer.parseInt(sc.nextLine());

        switch (op) {
            case 1 -> {
                produtos.values().forEach(System.out::println);
                System.out.print("ID do produto: ");
                Produto p = buscarProduto(Integer.parseInt(sc.nextLine()));
                System.out.print("Quantidade: ");
                int qtd = Integer.parseInt(sc.nextLine());

                if (qtd <= 0 || qtd > p.getEstoque()) {
                    throw new ErroSistemaException("Quantidade inválida ou estoque insuficiente.");
                }
                carrinho.add(new ItemCarrinho(p, qtd));
                System.out.println("Item adicionado ao carrinho!");
            }
            case 2 -> {
                if (carrinho.isEmpty()) { System.out.println("Carrinho vazio."); return; }
                double total = 0;
                for (ItemCarrinho item : carrinho) {
                    System.out.printf("- %dx %s = R$ %.2f\n", item.quantidade(), item.produto().getNome(), item.subtotal());
                    total += item.subtotal();
                }
                System.out.printf("Subtotal (sem descontos): R$ %.2f\n", total);
            }
            case 3 -> {
                if (carrinho.isEmpty()) throw new ErroSistemaException("Carrinho vazio!");
                System.out.print("CPF do cliente para o pedido: ");
                Cliente c = buscarCliente(sc.nextLine());

                for (ItemCarrinho item : carrinho) {
                    Produto p = item.produto();
                    if (item.quantidade() > p.getEstoque()) {
                        throw new ErroSistemaException("Estoque insuficiente para " + p.getNome());
                    }
                    p.setEstoque(p.getEstoque() - item.quantidade());
                }

                Pedido pedido = new Pedido(seqPedido++, c, carrinho);
                pedidos.add(pedido);
                carrinho.clear();
                System.out.println("Pedido finalizado com sucesso! " + pedido);
            }
            case 4 -> {
                carrinho.clear();
                System.out.println("Carrinho esvaziado.");
            }
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void menuRelatorios() {
        System.out.println("\n=== RELATÓRIO DE VENDAS ===");
        double faturamento = 0;
        for (Pedido p : pedidos) {
            System.out.println(p);
            faturamento += p.calcularTotal();
        }
        System.out.printf("Total de Pedidos: %d | Faturamento Total: R$ %.2f\n", pedidos.size(), faturamento);

        System.out.println("\n=== ALERTA DE ESTOQUE BAIXO (< 5 un.) ===");
        produtos.values().stream()
                .filter(p -> p.getEstoque() < 5)
                .forEach(System.out::println);
    }

    private static Produto buscarProduto(int id) throws ErroSistemaException {
        Produto p = produtos.get(id);
        if (p == null) throw new ErroSistemaException("Produto não encontrado.");
        return p;
    }

    private static Cliente buscarCliente(String cpf) throws ErroSistemaException {
        Cliente c = clientes.get(cpf);
        if (c == null) throw new ErroSistemaException("Cliente não encontrado.");
        return c;
    }

    private static void carregarDadosIniciais() {
        try {
            produtos.put(seqProduto, new Produto(seqProduto++, "Notebook Gamer", 4500.00, 3));
            produtos.put(seqProduto, new Produto(seqProduto++, "Mouse Sem Fio", 120.00, 15));
            clientes.put("11111111111", new Cliente("11111111111", "João Silva", "joao@email.com"));
            clientes.put("22222222222", new ClienteVIP("22222222222", "Maria Souza", "maria@email.com"));
        } catch (ErroSistemaException ignored) {}
    }
}