package com.example.pi3sem.desktop.model;

/**
 * Representa os dados de uma solicitação de envio de notificação.
 */
public class EnvioNotificacao {

    private Notificacao notificacao;
    private String link;

    public Notificacao getNotificacao() {
        return notificacao;
    }

    public void setNotificacao(Notificacao notificacao) {
        this.notificacao = notificacao;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }
}