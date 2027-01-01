package it.unibo;

import java.util.List;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import it.unibo.model.Esito;
import it.unibo.model.RichiestaScambio;

/** Le operazioni sulle richieste di scambio che il client può chiedere al server. */
@RemoteServiceRelativePath("scambio")
public interface ScambioService extends RemoteService {

	/** Invia una richiesta di scambio, a nome dell'utente loggato, all'autore dell'annuncio. */
	Esito inviaRichiesta(String annuncioId, String proposta);

	/** Restituisce le richieste ricevute dall'utente loggato, dalla più recente. */
	List<RichiestaScambio> getRicevute();

	/** Restituisce le richieste inviate dall'utente loggato, dalla più recente. */
	List<RichiestaScambio> getInviate();

	/** Accetta una richiesta in attesa ricevuta dall'utente loggato. */
	Esito accetta(String richiestaId);

	/** Rifiuta una richiesta in attesa ricevuta dall'utente loggato. */
	Esito rifiuta(String richiestaId);
}
