package com.delivery.pedidos.excepition;

public class ErroResponse {

    private boolean erro;
    private String mensagem;

    public ErroResponse(boolean erro, String mensagem) {
        this.erro = erro;
        this.mensagem = mensagem;
    }

    public boolean isErro() {
        return erro;
    }

    public String getMensagem() {
        return mensagem;
    }
}
