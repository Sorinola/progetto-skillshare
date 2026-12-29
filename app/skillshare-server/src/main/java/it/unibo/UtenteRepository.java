package it.unibo;

import java.util.concurrent.ConcurrentMap;

import org.mapdb.Serializer;

import it.unibo.model.Utente;

/** Legge e salva gli utenti nel database (pattern Repository). La chiave è lo username. */
public class UtenteRepository {

	@SuppressWarnings("unchecked")
	private ConcurrentMap<String, Utente> utenti() {
		return (ConcurrentMap<String, Utente>) (ConcurrentMap<String, ?>) DatabaseCore.getDB()
				.hashMap("utenti", Serializer.STRING, Serializer.JAVA)
				.createOrOpen();
	}

	/** Salva un nuovo utente. Restituisce false, senza salvare, se lo username esiste già. */
	public boolean aggiungi(Utente utente) {
		boolean aggiunto = utenti().putIfAbsent(utente.getUsername(), utente) == null;
		if (aggiunto) {
			DatabaseCore.commit();
		}
		return aggiunto;
	}

	/** Restituisce l'utente, oppure null se non esiste. */
	public Utente trova(String username) {
		return utenti().get(username);
	}
}
