package it.unibo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.model.Utente;

class UtenteManagerTest {

	private UtenteRepository repository;
	private PasswordHasher hasher;
	private UtenteManager manager;

	@BeforeEach
	void setUp() {
		DatabaseCore.enableTestMode();
		repository = new UtenteRepository();
		hasher = new PasswordHasher();
		manager = new UtenteManager(repository, hasher);
	}

	@AfterEach
	void tearDown() {
		DatabaseCore.disableTestMode();
	}

	@Test
	void registra_creaLAccount() {
		manager.registra("mario", "Mario Rossi", "1234");

		Utente utente = repository.trova("mario");
		assertNotNull(utente);
		assertEquals("Mario Rossi", utente.getNome());
	}

	@Test
	void registra_nonSalvaLaPasswordInChiaro() {
		manager.registra("mario", "Mario Rossi", "1234");

		String hash = repository.trova("mario").getPasswordHash();
		assertNotEquals("1234", hash);
		assertTrue(hasher.verifica("1234", hash));
		assertFalse(hasher.verifica("sbagliata", hash));
	}

	@Test
	void registra_rifiutaUsernameGiaUsato() {
		manager.registra("mario", "Mario Rossi", "1234");

		assertThrows(IllegalArgumentException.class,
				() -> manager.registra("mario", "Un altro Mario", "5678"));
		assertEquals("Mario Rossi", repository.trova("mario").getNome());
	}

	@Test
	void registra_rifiutaCampiMancanti() {
		assertThrows(IllegalArgumentException.class, () -> manager.registra("", "Mario", "1234"));
		assertThrows(IllegalArgumentException.class, () -> manager.registra("mario", "  ", "1234"));
		assertThrows(IllegalArgumentException.class, () -> manager.registra("mario", "Mario", null));
		assertNull(repository.trova("mario"));
	}

	@Test
	void login_riesceConCredenzialiGiuste() {
		manager.registra("mario", "Mario Rossi", "1234");

		Utente utente = manager.login("mario", "1234");
		assertEquals("Mario Rossi", utente.getNome());
	}

	@Test
	void login_nonMandaLHashAlClient() {
		manager.registra("mario", "Mario Rossi", "1234");

		assertNull(manager.login("mario", "1234").getPasswordHash());
		assertNotNull(repository.trova("mario").getPasswordHash());
	}

	@Test
	void login_rifiutaCredenzialiSbagliate() {
		manager.registra("mario", "Mario Rossi", "1234");

		assertNull(manager.login("mario", "sbagliata"));
		assertNull(manager.login("nessuno", "1234"));
		assertNull(manager.login("mario", ""));
	}

	@Test
	void getProfilo_restituisceNullSeLUtenteNonEsiste() {
		assertNull(manager.getProfilo("nessuno"));
		assertNull(manager.getProfilo(null));
	}
}
