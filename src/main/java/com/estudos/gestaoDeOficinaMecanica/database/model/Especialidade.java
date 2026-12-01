package com.estudos.gestaoDeOficinaMecanica.database.model;

public enum Especialidade {
    Motor(PermissaoOrdemServico.SOLICITAR_ORDEM_MOTOR),
    Eletrica(PermissaoOrdemServico.SOLICITAR_ORDEM_ELETRICA),
    Supensâo(PermissaoOrdemServico.SOLICITAR_ORDEM_SUSPENSAO);

    private final PermissaoOrdemServico permissaoOrdemServico;

    Especialidade(PermissaoOrdemServico permissaoOrdemServico) {
        this.permissaoOrdemServico = permissaoOrdemServico;
    }

    public PermissaoOrdemServico getPermissaoOrdemServico() {
        return permissaoOrdemServico;
    }
}
