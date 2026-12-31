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

	// --- #9 Modificare e rimuovere un annuncio ---

	@Test
	void modificaCambiaITestiMaNonIdAutoreEData() {
		Annuncio originale = manager.pubblica("mario", dati("Pasta fresca"));
		Annuncio nuovo = dati("Pasta fresca e gnocchi");
		nuovo.setId(originale.getId());
		nuovo.setDisponibilita("Domenica pomeriggio");

		manager.modifica("mario", nuovo);

		Annuncio salvato = repository.trova(originale.getId());
		assertEquals("Pasta fresca e gnocchi", salvato.getTitolo());
		assertEquals("Domenica pomeriggio", salvato.getDisponibilita());
		assertEquals("mario", salvato.getAutoreUsername());
		assertEquals(originale.getDataCreazione(), salvato.getDataCreazione());
		assertEquals(1, manager.getMiei("mario").size());
	}

	@Test
	void nonSiPuoModificareLAnnuncioDiUnAltro() {
		Annuncio originale = manager.pubblica("mario", dati("Pasta fresca"));
		Annuncio nuovo = dati("Rubato");
		nuovo.setId(originale.getId());

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> manager.modifica("luigi", nuovo));
		assertEquals("Puoi modificare solo i tuoi annunci.", e.getMessage());
		assertEquals("Pasta fresca", repository.trova(originale.getId()).getTitolo());
	}

	@Test
	void modificaConCampoVuotoNonSalva() {
		Annuncio originale = manager.pubblica("mario", dati("Pasta fresca"));
		Annuncio nuovo = dati("Pasta fresca");
		nuovo.setId(originale.getId());
		nuovo.setDisponibilita("  ");

		assertThrows(IllegalArgumentException.class, () -> manager.modifica("mario", nuovo));
		assertEquals("Sabato mattina", repository.trova(originale.getId()).getDisponibilita());
	}

	@Test
	void modificaDiUnAnnuncioCheNonEsiste() {
		Annuncio nuovo = dati("Fantasma");
		nuovo.setId("id-inesistente");

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> manager.modifica("mario", nuovo));
		assertEquals("Questo annuncio non esiste più.", e.getMessage());
	}

	@Test
	void rimuoviTogliLAnnuncioDaMieiEDalMarketplace() {
		Annuncio annuncio = manager.pubblica("mario", dati("Pasta fresca"));

		manager.rimuovi("mario", annuncio.getId());

		assertNull(repository.trova(annuncio.getId()));
		assertTrue(manager.getMiei("mario").isEmpty());
		assertTrue(manager.getAltri("luigi").isEmpty());
	}

	@Test
	void nonSiPuoEliminareLAnnuncioDiUnAltro() {
		Annuncio annuncio = manager.pubblica("mario", dati("Pasta fresca"));

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> manager.rimuovi("luigi", annuncio.getId()));
		assertEquals("Puoi eliminare solo i tuoi annunci.", e.getMessage());
		assertNotNull(repository.trova(annuncio.getId()));
	}

	@Test
	void senzaLoginNonSiModificaNeSiElimina() {
		Annuncio annuncio = manager.pubblica("mario", dati("Pasta fresca"));
		Annuncio nuovo = dati("Altro");
		nuovo.setId(annuncio.getId());

		assertThrows(IllegalArgumentException.class, () -> manager.modifica(null, nuovo));
		assertThrows(IllegalArgumentException.class, () -> manager.rimuovi(null, annuncio.getId()));
		assertNotNull(repository.trova(annuncio.getId()));
	}
}
