package com.estudos.gestaoDeOficinaMecanica.service;

import com.estudos.gestaoDeOficinaMecanica.database.model.Especialidade;
import com.estudos.gestaoDeOficinaMecanica.database.model.OrdemdeServico;
import com.estudos.gestaoDeOficinaMecanica.database.model.Peca;
import com.estudos.gestaoDeOficinaMecanica.database.repository.OrdemDeServicoRepository;
import com.estudos.gestaoDeOficinaMecanica.exception.EspecialidadeIncompativelException;
import com.estudos.gestaoDeOficinaMecanica.exception.PecaIndisponivelException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrdemServicoService {

    private final OrdemDeServicoRepository ordemRepository;

    public OrdemServicoService(OrdemDeServicoRepository ordemRepository) {
        this.ordemRepository = ordemRepository;
    }

    public List<OrdemdeServico> listarTodas() {
        return ordemRepository.findAll();
    }

    public OrdemdeServico buscarPorId(UUID id) {
        return ordemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ordem de Serviço não encontrada com id: " + id));
    }

    @Transactional
    public OrdemdeServico salvar(OrdemdeServico ordem) {
        if (ordem.getId() != null) {
            OrdemdeServico cadastrada = buscarPorId(ordem.getId());
            cadastrada.setDescricao(ordem.getDescricao());
            cadastrada.setTipoServico(ordem.getTipoServico());
            cadastrada.setMecanico(ordem.getMecanico());
            cadastrada.setPeca(ordem.getPeca());
            ordem = cadastrada;
        }
        validarPermissaoOrdemServico(ordem);

        validarEstoquePecas(ordem, "Não é possível salvar a ordem: peça fora de estoque no fornecedor.");

        return ordemRepository.save(ordem);
    }

    @Transactional
    public void excluir(UUID id) {
        ordemRepository.delete(buscarPorId(id));
    }

    // Alterar status para "Em Andamento"
    @Transactional
    public void iniciarServico(UUID id) {
        OrdemdeServico ordem = buscarPorId(id);

        if (ordem.getPeca() == null || ordem.getPeca().isEmpty()) {
            throw new PecaIndisponivelException(
                    "Não é possível iniciar o serviço sem pelo menos uma peça vinculada.");
        }
        validarEstoquePecas(ordem, "Não é possível iniciar o serviço: peça fora de estoque no fornecedor.");

        ordem.setStatus("Em Andamento");
        ordemRepository.save(ordem);
    }

    private void validarPermissaoOrdemServico(OrdemdeServico ordem) {
        if (ordem.getMecanico() == null) {
            return;
        }

        Especialidade tipoServico = ordem.getTipoServico();
        if (tipoServico == null
                || !ordem.getMecanico().temPermissaoOrdemServico(tipoServico.getPermissaoOrdemServico())) {
            throw new EspecialidadeIncompativelException(
                    "O mecânico selecionado não é especialista neste tipo de reparo.");
        }
    }

    // Regra 2: Controle de Fornecedores/Estoque
    private void validarEstoquePecas(OrdemdeServico ordem, String mensagemErro) {
        if (ordem.getPeca() != null) {
            for (Peca peca : ordem.getPeca()) {
                if (peca.getQuantidadeEstoque() <= 0) {
                    throw new PecaIndisponivelException(mensagemErro);
                }
            }
        }
    }
}
