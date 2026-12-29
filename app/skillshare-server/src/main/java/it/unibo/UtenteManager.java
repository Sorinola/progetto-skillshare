package it.unibo;

import it.unibo.model.Utente;

/** Le regole sugli utenti: controlli sui dati e registrazione. */
public class UtenteManager {

	private final UtenteRepository repository;
	private final PasswordHasher hasher;

	public UtenteManager(UtenteRepository repository, PasswordHasher hasher) {
		this.repository = repository;
		this.hasher = hasher;
	}

	public void registra(String username, String nome, String password) {
		if (vuoto(username) || vuoto(nome) || vuoto(password)) {
			throw new IllegalArgumentException("Compila tutti i campi.");
		}
		Utente utente = new Utente(username.trim(), hasher.calcolaHash(password), nome.trim());
		if (!repository.aggiungi(utente)) {
			throw new IllegalArgumentException("Username già usato: scegline un altro.");
		}
	}

	private boolean vuoto(String testo) {
		return testo == null || testo.trim().isEmpty();
	}
}
