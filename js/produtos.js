
const produtos = [
    {
        id: 1,
        nome: "Burger da Casa",
        categoria: "Hambúrgueres",
        descricao: "Pão brioche, carne artesanal, queijo e molho especial.",
        preco: 28.90,
        imagem: "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=700&q=80"
    },
    {
        id: 2,
        nome: "Cheddar Bacon",
        categoria: "Hambúrgueres",
        descricao: "Hambúrguer suculento, cheddar cremoso e bacon crocante.",
        preco: 32.90,
        imagem: "https://images.unsplash.com/photo-1553979459-d2229ba7433a?auto=format&fit=crop&w=700&q=80"
    },
    {
        id: 3,
        nome: "Pizza Margherita",
        categoria: "Pizzas",
        descricao: "Molho de tomate, muçarela, tomate e manjericão.",
        preco: 39.90,
        imagem: "https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?auto=format&fit=crop&w=700&q=80"
    },
    {
        id: 4,
        nome: "Pizza Calabresa",
        categoria: "Pizzas",
        descricao: "Calabresa fatiada, cebola e muçarela.",
        preco: 42.90,
        imagem: "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=700&q=80"
    },
    {
        id: 5,
        nome: "Suco de Laranja",
        categoria: "Bebidas",
        descricao: "Suco geladinho feito com laranjas selecionadas.",
        preco: 8.00,
        imagem: "https://images.unsplash.com/photo-1600271886742-f049cd451bba?auto=format&fit=crop&w=700&q=80"
    },
    {
        id: 6,
        nome: "Refrigerante",
        categoria: "Bebidas",
        descricao: "Lata de refrigerante bem gelada.",
        preco: 6.00,
        imagem: "https://images.unsplash.com/photo-1629203851122-3726ecdf080e?auto=format&fit=crop&w=700&q=80"
    },
    {
        id: 7,
        nome: "Brownie",
        categoria: "Sobremesas",
        descricao: "Brownie de chocolate com casquinha crocante.",
        preco: 12.00,
        imagem: "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=700&q=80"
    },
    {
        id: 8,
        nome: "Açaí",
        categoria: "Sobremesas",
        descricao: "Açaí cremoso com banana e granola.",
        preco: 16.00,
        imagem: "https://images.unsplash.com/photo-1590301157890-4810ed352733?auto=format&fit=crop&w=700&q=80"
    }
];

const listaProdutos = document.getElementById("lista-produtos");
const filtros = document.getElementById("filtros-categorias");
const contador = document.getElementById("contador-carrinho");
const aviso = document.getElementById("aviso");

// Formata os preços para reais.
function formatarPreco(valor) {
    return valor.toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });
}

// Recupera os itens salvos no navegador.
function obterCarrinho() {
    try {
        return JSON.parse(localStorage.getItem("checkout-cart")) || [];
    } catch {
        return [];
    }
}

// Atualiza o número de itens no botão do carrinho.
function atualizarContador() {
    const carrinho = obterCarrinho();

    const quantidade = carrinho.reduce(
        (total, item) => total + item.quantidade,
        0
    );

    contador.textContent = quantidade;
}

// Exibe uma mensagem na tela.
function mostrarAviso(mensagem) {
    aviso.textContent = mensagem;
    aviso.classList.add("visivel");

    clearTimeout(mostrarAviso.timeout);

    mostrarAviso.timeout = setTimeout(() => {
        aviso.classList.remove("visivel");
    }, 2200);
}

// Adiciona um produto ao carrinho demonstrativo.
function adicionarAoCarrinho(idProduto) {
    const produto = produtos.find(
        item => item.id === idProduto
    );

    if (!produto) return;

    const carrinho = obterCarrinho();

    const itemExistente = carrinho.find(
        item => item.id === idProduto
    );

    if (itemExistente) {
        itemExistente.quantidade += 1;
    } else {
        carrinho.push({
            id: produto.id,
            nome: produto.nome,
            preco: produto.preco,
            imagem: produto.imagem,
            quantidade: 1
        });
    }

    localStorage.setItem(
        "checkout-cart",
        JSON.stringify(carrinho)
    );

    atualizarContador();

    mostrarAviso(
        produto.nome + " adicionado ao carrinho!"
    );

    // Avisa outras partes do frontend que o carrinho mudou.
    window.dispatchEvent(
        new CustomEvent("checkout:cart-updated", {
            detail: { carrinho }
        })
    );
}

// Mostra os produtos na tela.
function renderizarProdutos(categoria = "Todos") {
    const filtrados = categoria === "Todos"
        ? produtos
        : produtos.filter(
            produto => produto.categoria === categoria
        );

    if (filtrados.length === 0) {
        listaProdutos.innerHTML =
            '<p class="vazio">Nenhum produto encontrado.</p>';

        return;
    }

    listaProdutos.innerHTML = filtrados.map(produto => `
        <article class="produto">

            <img
                class="produto-imagem"
                src="${produto.imagem}"
                alt="${produto.nome}"
                loading="lazy"
                onerror="this.src='https://placehold.co/600x400?text=Produto'"
            >

            <div class="produto-info">

                <span class="produto-categoria">
                    ${produto.categoria}
                </span>

                <h3>${produto.nome}</h3>

                <p class="produto-descricao">
                    ${produto.descricao}
                </p>

                <div class="produto-rodape">

                    <span class="preco">
                        ${formatarPreco(produto.preco)}
                    </span>

                    <button
                        class="botao-adicionar"
                        type="button"
                        data-adicionar="${produto.id}"
                        aria-label="Adicionar ${produto.nome} ao carrinho"
                    >
                        +
                    </button>

                </div>

            </div>

        </article>
    `).join("");
}

// Filtros de categorias.
filtros.addEventListener("click", function(evento) {
    const botao = evento.target.closest("[data-categoria]");

    if (!botao) return;

    document.querySelectorAll(".filtro").forEach(item => {
        item.classList.remove("ativo");
    });

    botao.classList.add("ativo");

    renderizarProdutos(botao.dataset.categoria);
});

// Botões de adicionar ao carrinho.
listaProdutos.addEventListener("click", function(evento) {
    const botao = evento.target.closest("[data-adicionar]");

    if (!botao) return;

    adicionarAoCarrinho(Number(botao.dataset.adicionar));
});

// Atualiza o contador caso o carrinho mude em outra aba.
window.addEventListener("storage", function(evento) {
    if (evento.key === "checkout-cart") {
        atualizarContador();
    }
});

// Inicialização da página.
renderizarProdutos();
atualizarContador();
