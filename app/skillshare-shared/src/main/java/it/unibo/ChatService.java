package it.unibo;

import java.util.List;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import it.unibo.model.Esito;
import it.unibo.model.Messaggio;

/** Le operazioni della chat che il client può chiedere al server. */
@RemoteServiceRelativePath("chat")
public interface ChatService extends RemoteService {

	/** Invia un messaggio, a nome dell'utente loggato, nella chat di una richiesta accettata. */
	Esito inviaMessaggio(String richiestaId, String testo);

	/** Restituisce i messaggi in ordine di invio. L'elenco è vuoto se la chat non è disponibile. */
	List<Messaggio> getMessaggi(String richiestaId);
}
