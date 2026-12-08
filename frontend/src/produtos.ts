
export interface Produto {
    id: number;
    nome: string;
    categoria: string;
    descricao: string;
    preco: number;
    imagem: string;
}

export const produtos: Produto[] = [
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
        imagem: "https://images.unsplash.com/photo-1598182198871-d3f4ab4fd181?auto=format&fit=crop&w=700&q=80"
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
