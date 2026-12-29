package it.unibo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.model.Annuncio;

class AnnuncioManagerTest {

	private AnnuncioRepository repository;
	private AnnuncioManager manager;

	@BeforeEach
	void setUp() {
		DatabaseCore.enableTestMode();
		repository = new AnnuncioRepository();
		manager = new AnnuncioManager(repository);
	}

	@AfterEach
	void tearDown() {
		DatabaseCore.disableTestMode();
	}

	private Annuncio dati(String titolo) {
		Annuncio a = new Annuncio();
		a.setTitolo(titolo);
		a.setCompetenza("Cucina");
		a.setDescrizione("Ti insegno a fare la pasta fresca");
		a.setDisponibilita("Sabato mattina");
		a.setControprestazione("Lezione di inglese");
		return a;
	}

	@Test
	void pubblica_salvaLAnnuncioConAutoreIdEData() {
		Annuncio salvato = manager.pubblica("mario", dati("Pasta fresca"));

		Annuncio letto = repository.trova(salvato.getId());
		assertNotNull(letto);
		assertEquals("mario", letto.getAutoreUsername());
		assertEquals("Pasta fresca", letto.getTitolo());
		assertTrue(letto.getDataCreazione() > 0);
	}

	@Test
	void pubblica_ignoraAutoreEIdMandatiDalClient() {
		Annuncio falso = dati("Pasta fresca");
		falso.setAutoreUsername("luigi");
		falso.setId("id-scelto-dal-client");

		Annuncio salvato = manager.pubblica("mario", falso);

		assertEquals("mario", salvato.getAutoreUsername());
		assertNotEquals("id-scelto-dal-client", salvato.getId());
	}

	@Test
	void pubblica_rifiutaCampiMancanti() {
		Annuncio senzaTitolo = dati("  ");
		Annuncio senzaControprestazione = dati("Pasta fresca");
		senzaControprestazione.setControprestazione(null);

		assertThrows(IllegalArgumentException.class, () -> manager.pubblica("mario", senzaTitolo));
		assertThrows(IllegalArgumentException.class,
				() -> manager.pubblica("mario", senzaControprestazione));
		assertTrue(repository.tutti().isEmpty());
	}

	@Test
	void pubblica_rifiutaSeNessunoHaFattoIlLogin() {
		assertThrows(IllegalArgumentException.class, () -> manager.pubblica(null, dati("Pasta fresca")));
		assertTrue(repository.tutti().isEmpty());
	}

	@Test
	void getMieiEGetAltri_separanoGliAnnunciPerAutore() {
		manager.pubblica("mario", dati("Pasta fresca"));
		manager.pubblica("luigi", dati("Chitarra"));

		List<Annuncio> miei = manager.getMiei("mario");
		List<Annuncio> altri = manager.getAltri("mario");

		assertEquals(1, miei.size());
		assertEquals("Pasta fresca", miei.get(0).getTitolo());
		assertEquals(1, altri.size());
		assertEquals("Chitarra", altri.get(0).getTitolo());
	}

	@Test
	void getAltri_mostraPrimaIlPiuRecente() {
		Annuncio vecchio = dati("Vecchio");
		vecchio.setId("1");
		vecchio.setAutoreUsername("luigi");
		vecchio.setDataCreazione(1000);
		Annuncio nuovo = dati("Nuovo");
		nuovo.setId("2");
		nuovo.setAutoreUsername("anna");
		nuovo.setDataCreazione(2000);
		repository.aggiungi(vecchio);
		repository.aggiungi(nuovo);

		List<Annuncio> altri = manager.getAltri("mario");

		assertEquals("Nuovo", altri.get(0).getTitolo());
		assertEquals("Vecchio", altri.get(1).getTitolo());
	}
}
