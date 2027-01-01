package it.unibo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentNavigableMap;

import org.mapdb.Serializer;

import it.unibo.model.Messaggio;

/**
 * Legge e salva i messaggi della chat nel database (pattern Repository).
 * La chiave è un numero che cresce a ogni messaggio, così restano in ordine di invio.
 */
public class MessaggioRepository {

	@SuppressWarnings("unchecked")
	private ConcurrentNavigableMap<Long, Messaggio> messaggi() {
		return (ConcurrentNavigableMap<Long, Messaggio>) (ConcurrentNavigableMap<Long, ?>) DatabaseCore.getDB()
				.treeMap("messaggi", Serializer.LONG, Serializer.JAVA)
				.createOrOpen();
	}

	/** Aggiunge il messaggio dopo tutti gli altri. */
	public synchronized void aggiungi(Messaggio messaggio) {
		ConcurrentNavigableMap<Long, Messaggio> messaggi = messaggi();
		long chiave = messaggi.isEmpty() ? 1 : messaggi.lastKey() + 1;
		messaggi.put(chiave, messaggio);
		DatabaseCore.commit();
	}

	/** Restituisce i messaggi di una richiesta, in ordine di invio. */
	public List<Messaggio> diRichiesta(String richiestaId) {
		List<Messaggio> risultato = new ArrayList<>();
		for (Messaggio messaggio : messaggi().values()) {
			if (messaggio.getRichiestaId().equals(richiestaId)) {
				risultato.add(messaggio);
			}
		}
		return risultato;
	}
}
