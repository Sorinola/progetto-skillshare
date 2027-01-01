package it.unibo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

import org.mapdb.Serializer;

import it.unibo.model.RichiestaScambio;

/** Legge e salva le richieste di scambio nel database (pattern Repository). La chiave è l'id. */
public class ScambioRepository {

	@SuppressWarnings("unchecked")
	private ConcurrentMap<String, RichiestaScambio> richieste() {
		return (ConcurrentMap<String, RichiestaScambio>) (ConcurrentMap<String, ?>) DatabaseCore.getDB()
				.hashMap("richieste", Serializer.STRING, Serializer.JAVA)
				.createOrOpen();
	}

	/** Salva la richiesta: la aggiunge se è nuova, la aggiorna se esiste già. */
	public void salva(RichiestaScambio richiesta) {
		richieste().put(richiesta.getId(), richiesta);
		DatabaseCore.commit();
	}

	/** Restituisce la richiesta, oppure null se non esiste. */
	public RichiestaScambio trova(String id) {
		return id == null ? null : richieste().get(id);
	}

	/** Restituisce tutte le richieste, senza un ordine preciso. */
	public List<RichiestaScambio> tutte() {
		return new ArrayList<>(richieste().values());
	}
}
