package it.unibo;

import java.util.List;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import it.unibo.model.Annuncio;
import it.unibo.model.Esito;

/** Le operazioni sugli annunci che il client può chiedere al server. */
@RemoteServiceRelativePath("annunci")
public interface AnnuncioService extends RemoteService {

	/** Pubblica un annuncio dell'utente loggato. Non riesce se manca un campo. */
	Esito pubblica(Annuncio annuncio);

	/** Modifica un annuncio dell'utente loggato (annuncio.getId() dice quale). */
	Esito modifica(Annuncio annuncio);

	/** Elimina un annuncio dell'utente loggato. */
	Esito rimuovi(String annuncioId);

	/** Restituisce gli annunci dell'utente loggato, dal più recente. */
	List<Annuncio> getMiei();

	/** Restituisce gli annunci degli altri utenti, dal più recente. */
	List<Annuncio> getAltri();
}
