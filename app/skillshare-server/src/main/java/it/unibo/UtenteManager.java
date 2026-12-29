package it.unibo;

import it.unibo.model.Utente;

/** Le regole sugli utenti: registrazione, login e profilo. */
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

	/** Restituisce l'utente, oppure null se username o password sono sbagliati. */
	public Utente login(String username, String password) {
		if (vuoto(username) || vuoto(password)) {
			return null;
		}
		Utente utente = repository.trova(username.trim());
		if (utente == null || !hasher.verifica(password, utente.getPasswordHash())) {
			return null;
		}
		return senzaPassword(utente);
	}

	/** Restituisce i dati di un utente, oppure null se non esiste. */
	public Utente getProfilo(String username) {
		Utente utente = username == null ? null : repository.trova(username);
		return utente == null ? null : senzaPassword(utente);
	}

	/** Copia l'utente senza l'hash della password, che non deve mai uscire dal server. */
	private Utente senzaPassword(Utente utente) {
		Utente copia = new Utente(utente.getUsername(), null, utente.getNome());
		copia.setBio(utente.getBio());
		copia.setFotoUrl(utente.getFotoUrl());
		copia.setTagCompetenze(utente.getTagCompetenze());
		return copia;
	}

	private boolean vuoto(String testo) {
		return testo == null || testo.trim().isEmpty();
	}
}
