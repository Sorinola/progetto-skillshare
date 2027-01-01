package it.unibo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import it.unibo.model.Annuncio;
import it.unibo.model.RichiestaScambio;
import it.unibo.model.StatoRichiesta;

/** Le regole sulle richieste di scambio. */
public class ScambioManager {

	private final ScambioRepository repository;
	private final AnnuncioRepository annunci;

	public ScambioManager(ScambioRepository repository, AnnuncioRepository annunci) {
		this.repository = repository;
		this.annunci = annunci;
	}

	/** synchronized: due invii nello stesso momento non devono creare due richieste uguali. */
	public synchronized void inviaRichiesta(String richiedente, String annuncioId, String proposta) {
		if (richiedente == null) {
			throw new IllegalArgumentException("Devi fare il login.");
		}
		if (proposta == null || proposta.trim().isEmpty()) {
			throw new IllegalArgumentException("Scrivi cosa offri in cambio.");
		}
		Annuncio annuncio = annuncioId == null ? null : annunci.trova(annuncioId);
		if (annuncio == null) {
			throw new IllegalArgumentException("Questo annuncio non esiste più.");
		}
		if (annuncio.getAutoreUsername().equals(richiedente)) {
			throw new IllegalArgumentException("Non puoi richiedere uno scambio su un tuo annuncio.");
		}
		if (haRichiestaInAttesa(richiedente, annuncioId)) {
			throw new IllegalArgumentException("Hai già una richiesta in attesa per questo annuncio.");
		}

		RichiestaScambio richiesta = new RichiestaScambio();
		richiesta.setId(UUID.randomUUID().toString());
		richiesta.setAnnuncioId(annuncioId);
		richiesta.setRichiedenteUsername(richiedente);
		richiesta.setDestinatarioUsername(annuncio.getAutoreUsername());
		richiesta.setProposta(proposta.trim());
		richiesta.setStato(StatoRichiesta.IN_ATTESA);
		richiesta.setDataCreazione(System.currentTimeMillis());
		repository.salva(richiesta);
	}

	/** Accetta una richiesta in attesa. Può farlo solo chi l'ha ricevuta. */
	public synchronized void accetta(String username, String richiestaId) {
		rispondi(username, richiestaId, StatoRichiesta.ACCETTATA);
	}

	/** Rifiuta una richiesta in attesa. Può farlo solo chi l'ha ricevuta. */
	public synchronized void rifiuta(String username, String richiestaId) {
		rispondi(username, richiestaId, StatoRichiesta.RIFIUTATA);
	}

	private void rispondi(String username, String richiestaId, StatoRichiesta nuovoStato) {
		if (username == null) {
			throw new IllegalArgumentException("Devi fare il login.");
		}
		RichiestaScambio richiesta = repository.trova(richiestaId);
		if (richiesta == null) {
			throw new IllegalArgumentException("Questa richiesta non esiste.");
		}
		if (!richiesta.getDestinatarioUsername().equals(username)) {
			throw new IllegalArgumentException("Puoi rispondere solo alle richieste che hai ricevuto.");
		}
		if (richiesta.getStato() != StatoRichiesta.IN_ATTESA) {
			throw new IllegalArgumentException("Hai già risposto a questa richiesta.");
		}
		richiesta.setStato(nuovoStato);
		repository.salva(richiesta);
	}

	/** Restituisce le richieste ricevute dall'utente, dalla più recente. */
	public List<RichiestaScambio> getRicevute(String username) {
		List<RichiestaScambio> ricevute = new ArrayList<>();
		for (RichiestaScambio richiesta : repository.tutte()) {
			if (richiesta.getDestinatarioUsername().equals(username)) {
				ricevute.add(richiesta);
			}
		}
		ricevute.sort(Comparator.comparingLong(RichiestaScambio::getDataCreazione).reversed());
		return ricevute;
	}

	/** Restituisce le richieste inviate dall'utente, dalla più recente. */
	public List<RichiestaScambio> getInviate(String username) {
		List<RichiestaScambio> inviate = new ArrayList<>();
		for (RichiestaScambio richiesta : repository.tutte()) {
			if (richiesta.getRichiedenteUsername().equals(username)) {
				inviate.add(richiesta);
			}
		}
		inviate.sort(Comparator.comparingLong(RichiestaScambio::getDataCreazione).reversed());
		return inviate;
	}

	private boolean haRichiestaInAttesa(String richiedente, String annuncioId) {
		for (RichiestaScambio richiesta : repository.tutte()) {
			if (richiesta.getStato() == StatoRichiesta.IN_ATTESA
					&& richiesta.getRichiedenteUsername().equals(richiedente)
					&& richiesta.getAnnuncioId().equals(annuncioId)) {
				return true;
			}
		}
		return false;
	}
}
