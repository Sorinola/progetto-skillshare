package it.unibo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import it.unibo.model.Annuncio;

/** Le regole sugli annunci: pubblicazione ed elenchi. */
public class AnnuncioManager {

	private static final Comparator<Annuncio> DAL_PIU_RECENTE =
			Comparator.comparingLong(Annuncio::getDataCreazione).reversed();

	private final AnnuncioRepository repository;

	public AnnuncioManager(AnnuncioRepository repository) {
		this.repository = repository;
	}

	/**
	 * Pubblica un annuncio a nome di autoreUsername. Dal client arrivano solo i testi:
	 * id, autore e data li decide il server.
	 */
	public Annuncio pubblica(String autoreUsername, Annuncio dati) {
		if (autoreUsername == null) {
			throw new IllegalArgumentException("Devi fare il login per pubblicare un annuncio.");
		}
		if (dati == null || vuoto(dati.getTitolo()) || vuoto(dati.getCompetenza())
				|| vuoto(dati.getDescrizione()) || vuoto(dati.getDisponibilita())
				|| vuoto(dati.getControprestazione())) {
			throw new IllegalArgumentException("Compila tutti i campi.");
		}
		Annuncio annuncio = new Annuncio();
		annuncio.setId(UUID.randomUUID().toString());
		annuncio.setAutoreUsername(autoreUsername);
		annuncio.setTitolo(dati.getTitolo().trim());
		annuncio.setCompetenza(dati.getCompetenza().trim());
		annuncio.setDescrizione(dati.getDescrizione().trim());
		annuncio.setDisponibilita(dati.getDisponibilita().trim());
		annuncio.setControprestazione(dati.getControprestazione().trim());
		annuncio.setDataCreazione(System.currentTimeMillis());
		repository.aggiungi(annuncio);
		return annuncio;
	}

	/** Gli annunci pubblicati da username, dal più recente. */
	public List<Annuncio> getMiei(String username) {
		List<Annuncio> risultato = new ArrayList<>();
		for (Annuncio annuncio : repository.tutti()) {
			if (annuncio.getAutoreUsername().equals(username)) {
				risultato.add(annuncio);
			}
		}
		risultato.sort(DAL_PIU_RECENTE);
		return risultato;
	}

	/** Gli annunci pubblicati da tutti tranne username, dal più recente. */
	public List<Annuncio> getAltri(String username) {
		List<Annuncio> risultato = new ArrayList<>();
		for (Annuncio annuncio : repository.tutti()) {
			if (!annuncio.getAutoreUsername().equals(username)) {
				risultato.add(annuncio);
			}
		}
		risultato.sort(DAL_PIU_RECENTE);
		return risultato;
	}

	private boolean vuoto(String testo) {
		return testo == null || testo.trim().isEmpty();
	}
}
