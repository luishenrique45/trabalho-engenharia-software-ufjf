package com.estudos.gestaoDeOficinaMecanica;

import com.estudos.gestaoDeOficinaMecanica.controller.OrdemServicoController;
import com.estudos.gestaoDeOficinaMecanica.database.model.Especialidade;
import com.estudos.gestaoDeOficinaMecanica.database.model.OrdemdeServico;
import com.estudos.gestaoDeOficinaMecanica.database.repository.OrdemDeServicoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GestaoDeOficinaMecanicaApplicationTests {

	@Autowired
	private OrdemServicoController ordemServicoController;

	@Autowired
	private OrdemDeServicoRepository ordemRepository;

	@Autowired
	private EntityManager entityManager;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	@DisplayName("Deve excluir a ordem do banco e removê-la do dashboard")
	void deveExcluirOrdemDoBancoEDoDashboard() {
		OrdemdeServico ordem = new OrdemdeServico();
		ordem.setDescricao("Troca de óleo");
		ordem.setTipoServico(Especialidade.Motor);
		var id = ordemRepository.saveAndFlush(ordem).getId();
		var redirect = new RedirectAttributesModelMap();

		assertEquals("redirect:/ordens", ordemServicoController.excluir(id, redirect));
		assertEquals("Ordem de Serviço excluída com sucesso!", redirect.getFlashAttributes().get("mensagemSucesso"));
		entityManager.flush();
		entityManager.clear();
		assertFalse(ordemRepository.existsById(id));

		var model = new ExtendedModelMap();
		assertEquals("ordens/dashboard", ordemServicoController.dashboard(model));
		var ordens = assertInstanceOf(java.util.List.class, model.get("ordens"));
		for (Object item : ordens) {
			assertNotEquals(id, assertInstanceOf(OrdemdeServico.class, item).getId());
		}
	}

}
