```mermaid
classDiagram
    class Exception {
        <<Java Standard>>
    }

    class ErroSistemaException {
        +ErroSistemaException(String msg)
    }

    class Pagavel {
        <<interface>>
        +calcularTotal() double
    }

    class ItemCarrinho {
        <<record>>
        -Produto produto
        -int quantidade
        +subtotal() double
    }

    class Cliente {
        -String cpf
        -String nome
        -String email
        +Cliente(String cpf, String nome, String email)
        +getDesconto() double
        +getCpf() String
        +setCpf(String cpf) void
        +getNome() String
        +setNome(String nome) void
        +getEmail() String
        +setEmail(String email) void
        +toString() String
    }

    class ClienteVIP {
        +ClienteVIP(String cpf, String nome, String email)
        +getDesconto() double
        +toString() String
    }

    class Produto {
        -int id
        -int estoque
        -String nome
        -double preco
        +Produto(int id, String nome, double preco, int estoque)
        +getId() int
        +getNome() String
        +getPreco() double
        +getEstoque() int
        +setNome(String nome) void
        +setPreco(double preco) void
        +setEstoque(int estoque) void
        +toString() String
    }

    class Pedido {
        -int numero
        -Cliente cliente
        -List~ItemCarrinho~ itens
        +Pedido(int numero, Cliente cliente, List~ItemCarrinho~ itens)
        +getNumero() int
        +getCliente() Cliente
        +calcularTotal() double
        +toString() String
    }

    class Ecommerce {
        -Scanner sc\(-Map~Integer, Produto~ produtos\)
        -Map~String, Cliente~ clientes\(-List~Pedido~ pedidos\)
        -List~ItemCarrinho~ carrinho\(-int seqProduto\)
        -int seqPedido\(+main(String[] args)\) void
        -menuProdutos()\$ void
        -menuClientes()\$ void
        -menuCarrinho()\$ void
        -menuRelatorios()\$ void
        -buscarProduto(int id)\$ Produto
        -buscarCliente(String cpf)\$ Cliente
        -carregarDadosIniciais()\$ void
    }

    %% Relacionamentos
    Exception <|-- ErroSistemaException : herda
    Cliente <|-- ClienteVIP : herda
    Pagavel <|.. Pedido : implementa

    ItemCarrinho --> "1" Produto : referencia
    Pedido --> "1" Cliente : pertence a
    Pedido *-- "*" ItemCarrinho : contém

    Ecommerce o-- "*" Produto : gerencia
    Ecommerce o-- "*" Cliente : gerencia
    Ecommerce o-- "*" Pedido : armazena
    Ecommerce o-- "*" ItemCarrinho : mantém no carrinho
    Ecommerce ..> ErroSistemaException : lança/trata
```
