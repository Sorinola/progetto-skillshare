package it.unibo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

import org.mapdb.Serializer;

import it.unibo.model.Annuncio;

/** Legge e salva gli annunci nel database (pattern Repository). La chiave è l'id dell'annuncio. */
public class AnnuncioRepository {

	@SuppressWarnings("unchecked")
	private ConcurrentMap<String, Annuncio> annunci() {
		return (ConcurrentMap<String, Annuncio>) (ConcurrentMap<String, ?>) DatabaseCore.getDB()
				.hashMap("annunci", Serializer.STRING, Serializer.JAVA)
				.createOrOpen();
	}

	/** Salva un nuovo annuncio. Restituisce false, senza salvare, se l'id esiste già. */
	public boolean aggiungi(Annuncio annuncio) {
		boolean aggiunto = annunci().putIfAbsent(annuncio.getId(), annuncio) == null;
		if (aggiunto) {
			DatabaseCore.commit();
		}
		return aggiunto;
	}

	/** Sostituisce un annuncio già salvato con la sua versione modificata. */
	public void aggiorna(Annuncio annuncio) {
		annunci().put(annuncio.getId(), annuncio);
		DatabaseCore.commit();
	}

	/** Cancella l'annuncio con questo id. Restituisce false se non esisteva. */
	public boolean rimuovi(String id) {
		boolean rimosso = id != null && annunci().remove(id) != null;
		if (rimosso) {
			DatabaseCore.commit();
		}
		return rimosso;
	}

	/** Restituisce l'annuncio, oppure null se non esiste. */
	public Annuncio trova(String id) {
		return id == null ? null : annunci().get(id);
	}

	/** Restituisce tutti gli annunci salvati, in nessun ordine particolare. */
	public List<Annuncio> tutti() {
		return new ArrayList<>(annunci().values());
	}
}
