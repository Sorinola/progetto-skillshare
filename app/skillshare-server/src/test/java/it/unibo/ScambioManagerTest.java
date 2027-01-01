package it.unibo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.model.Annuncio;
import it.unibo.model.RichiestaScambio;
import it.unibo.model.StatoRichiesta;

class ScambioManagerTest {

	private ScambioRepository repository;
	private ScambioManager manager;

	@BeforeEach
	void setUp() {
		DatabaseCore.enableTestMode();
		repository = new ScambioRepository();
		// Un solo annuncio, "a1", scritto da luca.
		manager = new ScambioManager(repository, new AnnuncioRepository() {
			@Override
			public Annuncio trova(String id) {
				if (!"a1".equals(id)) {
					return null;
				}
				Annuncio annuncio = new Annuncio();
				annuncio.setId("a1");
				annuncio.setAutoreUsername("luca");
				return annuncio;
			}
		});
	}

	@AfterEach
	void tearDown() {
		DatabaseCore.disableTestMode();
	}

	@Test
	void inviaRichiesta_laSalvaInAttesaTraLeRicevuteDellAutore() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");

		List<RichiestaScambio> ricevute = manager.getRicevute("luca");
		assertEquals(1, ricevute.size());
		RichiestaScambio richiesta = ricevute.get(0);
		assertEquals("a1", richiesta.getAnnuncioId());
		assertEquals("mario", richiesta.getRichiedenteUsername());
		assertEquals("Lezioni di chitarra", richiesta.getProposta());
		assertEquals(StatoRichiesta.IN_ATTESA, richiesta.getStato());
	}

	@Test
	void inviaRichiesta_rifiutaUnAnnuncioProprio() {
		assertThrows(IllegalArgumentException.class,
				() -> manager.inviaRichiesta("luca", "a1", "Lezioni di chitarra"));
		assertTrue(repository.tutte().isEmpty());
	}

	@Test
	void inviaRichiesta_rifiutaUnaRichiestaDuplicata() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");

		assertThrows(IllegalArgumentException.class,
				() -> manager.inviaRichiesta("mario", "a1", "Lezioni di inglese"));
		assertEquals(1, repository.tutte().size());
	}

	@Test
	void inviaRichiesta_permetteDiRiprovareDopoUnRifiuto() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");
		RichiestaScambio rifiutata = repository.tutte().get(0);
		rifiutata.setStato(StatoRichiesta.RIFIUTATA);
		repository.salva(rifiutata);

		manager.inviaRichiesta("mario", "a1", "Lezioni di inglese");
		assertEquals(2, repository.tutte().size());
	}

	@Test
	void inviaRichiesta_rifiutaDatiMancanti() {
		assertThrows(IllegalArgumentException.class, () -> manager.inviaRichiesta(null, "a1", "Chitarra"));
		assertThrows(IllegalArgumentException.class, () -> manager.inviaRichiesta("mario", "a1", "  "));
		assertThrows(IllegalArgumentException.class, () -> manager.inviaRichiesta("mario", "altro", "Chitarra"));
		assertThrows(IllegalArgumentException.class, () -> manager.inviaRichiesta("mario", null, "Chitarra"));
		assertTrue(repository.tutte().isEmpty());
	}

	@Test
	void getRicevute_mostraSoloLeMieDallaPiuRecente() {
		salva("vecchia", "luca", 1000);
		salva("nuova", "luca", 2000);
		salva("altrui", "anna", 3000);

		List<RichiestaScambio> ricevute = manager.getRicevute("luca");
		assertEquals(2, ricevute.size());
		assertEquals("nuova", ricevute.get(0).getId());
		assertEquals("vecchia", ricevute.get(1).getId());
		assertTrue(manager.getRicevute(null).isEmpty());
	}

	// --- #11 Accettare o rifiutare richieste ---

	@Test
	void accetta_passaAdAccettataEIlRichiedenteLoVede() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");

		manager.accetta("luca", idUnicaRichiesta());

		assertEquals(StatoRichiesta.ACCETTATA, manager.getInviate("mario").get(0).getStato());
	}

	@Test
	void rifiuta_passaARifiutata() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");

		manager.rifiuta("luca", idUnicaRichiesta());

		assertEquals(StatoRichiesta.RIFIUTATA, manager.getInviate("mario").get(0).getStato());
	}

	@Test
	void soloIlDestinatarioPuoRispondere() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");
		String id = idUnicaRichiesta();

		for (String altro : new String[] { "mario", "anna", null }) {
			assertThrows(IllegalArgumentException.class, () -> manager.accetta(altro, id));
			assertThrows(IllegalArgumentException.class, () -> manager.rifiuta(altro, id));
		}
		assertEquals(StatoRichiesta.IN_ATTESA, repository.trova(id).getStato());
	}

	@Test
	void nonSiPuoRispondereDueVolte() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");
		String id = idUnicaRichiesta();
		manager.accetta("luca", id);

		assertThrows(IllegalArgumentException.class, () -> manager.rifiuta("luca", id));
		assertEquals(StatoRichiesta.ACCETTATA, repository.trova(id).getStato());
	}

	@Test
	void nonSiPuoRispondereAUnaRichiestaCheNonEsiste() {
		assertThrows(IllegalArgumentException.class, () -> manager.accetta("luca", "inesistente"));
		assertThrows(IllegalArgumentException.class, () -> manager.rifiuta("luca", null));
	}

	@Test
	void getInviate_mostraSoloLeMie() {
		manager.inviaRichiesta("mario", "a1", "Lezioni di chitarra");
		manager.inviaRichiesta("anna", "a1", "Lezioni di inglese");

		List<RichiestaScambio> inviate = manager.getInviate("mario");
		assertEquals(1, inviate.size());
		assertEquals("Lezioni di chitarra", inviate.get(0).getProposta());
		assertTrue(manager.getInviate("luca").isEmpty());
	}

	private String idUnicaRichiesta() {
		return repository.tutte().get(0).getId();
	}

	private void salva(String id, String destinatario, long data) {
		RichiestaScambio richiesta = new RichiestaScambio();
		richiesta.setId(id);
		richiesta.setDestinatarioUsername(destinatario);
		richiesta.setDataCreazione(data);
		repository.salva(richiesta);
	}
}
