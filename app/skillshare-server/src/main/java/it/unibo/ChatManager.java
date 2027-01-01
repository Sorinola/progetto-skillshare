package it.unibo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import it.unibo.model.Messaggio;
import it.unibo.model.RichiestaScambio;
import it.unibo.model.StatoRichiesta;

/** Le regole della chat: la usano solo i due utenti di una richiesta accettata. */
public class ChatManager {

	private final MessaggioRepository messaggi;
	private final ScambioRepository richieste;

	public ChatManager(MessaggioRepository messaggi, ScambioRepository richieste) {
		this.messaggi = messaggi;
		this.richieste = richieste;
	}

	public void inviaMessaggio(String mittente, String richiestaId, String testo) {
		if (mittente == null) {
			throw new IllegalArgumentException("Devi fare il login.");
		}
		if (!chatDisponibile(mittente, richiestaId)) {
			throw new IllegalArgumentException("La chat non è disponibile per questa richiesta.");
		}
		if (testo == null || testo.trim().isEmpty()) {
			throw new IllegalArgumentException("Scrivi un messaggio.");
		}
		Messaggio messaggio = new Messaggio();
		messaggio.setId(UUID.randomUUID().toString());
		messaggio.setRichiestaId(richiestaId);
		messaggio.setMittenteUsername(mittente);
		messaggio.setTesto(testo.trim());
		messaggio.setDataInvio(System.currentTimeMillis());
		messaggi.aggiungi(messaggio);
	}

	/** Restituisce i messaggi in ordine di invio. L'elenco è vuoto se la chat non è disponibile. */
	public List<Messaggio> getMessaggi(String username, String richiestaId) {
		if (!chatDisponibile(username, richiestaId)) {
			return new ArrayList<>();
		}
		return messaggi.diRichiesta(richiestaId);
	}

	private boolean chatDisponibile(String username, String richiestaId) {
		RichiestaScambio richiesta = richieste.trova(richiestaId);
		return richiesta != null
				&& richiesta.getStato() == StatoRichiesta.ACCETTATA
				&& (richiesta.getRichiedenteUsername().equals(username)
						|| richiesta.getDestinatarioUsername().equals(username));
	}
}
