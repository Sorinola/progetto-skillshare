package it.unibo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.model.Messaggio;
import it.unibo.model.RichiestaScambio;
import it.unibo.model.StatoRichiesta;

class ChatManagerTest {

	private ScambioRepository richieste;
	private ChatManager manager;

	@BeforeEach
	void setUp() {
		DatabaseCore.enableTestMode();
		richieste = new ScambioRepository();
		manager = new ChatManager(new MessaggioRepository(), richieste);
		// Mario ha chiesto uno scambio a luca, che ha accettato.
		salvaRichiesta("r1", StatoRichiesta.ACCETTATA);
	}

	@AfterEach
	void tearDown() {
		DatabaseCore.disableTestMode();
	}

	@Test
	void ilMessaggioInviatoLoVedonoEntrambi() {
		manager.inviaMessaggio("mario", "r1", "Ci vediamo martedì su Meet");

		for (String username : new String[] { "mario", "luca" }) {
			List<Messaggio> messaggi = manager.getMessaggi(username, "r1");
			assertEquals(1, messaggi.size());
			assertEquals("Ci vediamo martedì su Meet", messaggi.get(0).getTesto());
			assertEquals("mario", messaggi.get(0).getMittenteUsername());
		}
	}

	@Test
	void iMessaggiSonoInOrdineDiInvio() {
		for (int i = 0; i < 20; i++) {
			manager.inviaMessaggio(i % 2 == 0 ? "mario" : "luca", "r1", "Messaggio " + i);
		}

		List<Messaggio> messaggi = manager.getMessaggi("luca", "r1");
		assertEquals(20, messaggi.size());
		for (int i = 0; i < 20; i++) {
			assertEquals("Messaggio " + i, messaggi.get(i).getTesto());
		}
	}

	@Test
	void laChatNonEDisponibileSeLaRichiestaNonEAccettata() {
		salvaRichiesta("attesa", StatoRichiesta.IN_ATTESA);
		salvaRichiesta("rifiutata", StatoRichiesta.RIFIUTATA);

		for (String id : new String[] { "attesa", "rifiutata", "inesistente", null }) {
			assertThrows(IllegalArgumentException.class, () -> manager.inviaMessaggio("mario", id, "Ciao"));
			assertTrue(manager.getMessaggi("mario", id).isEmpty());
		}
	}

	@Test
	void unAltroUtenteNonPuoLeggereNeScrivere() {
		manager.inviaMessaggio("mario", "r1", "Ciao");

		for (String altro : new String[] { "anna", null }) {
			assertThrows(IllegalArgumentException.class, () -> manager.inviaMessaggio(altro, "r1", "Ciao"));
			assertTrue(manager.getMessaggi(altro, "r1").isEmpty());
		}
	}

	@Test
	void ogniRichiestaHaLaSuaChat() {
		salvaRichiesta("r2", StatoRichiesta.ACCETTATA);
		manager.inviaMessaggio("mario", "r1", "Ciao");

		assertTrue(manager.getMessaggi("mario", "r2").isEmpty());
	}

	@Test
	void unMessaggioVuotoNonSiInvia() {
		assertThrows(IllegalArgumentException.class, () -> manager.inviaMessaggio("mario", "r1", "  "));
		assertThrows(IllegalArgumentException.class, () -> manager.inviaMessaggio("mario", "r1", null));
		assertTrue(manager.getMessaggi("mario", "r1").isEmpty());
	}

	private void salvaRichiesta(String id, StatoRichiesta stato) {
		RichiestaScambio richiesta = new RichiestaScambio();
		richiesta.setId(id);
		richiesta.setRichiedenteUsername("mario");
		richiesta.setDestinatarioUsername("luca");
		richiesta.setStato(stato);
		richieste.salva(richiesta);
	}
}
