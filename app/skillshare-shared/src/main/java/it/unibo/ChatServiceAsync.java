package it.unibo;

import java.util.List;

import com.google.gwt.user.client.rpc.AsyncCallback;

import it.unibo.model.Esito;
import it.unibo.model.Messaggio;

/** Versione asincrona di ChatService, usata dal client. */
public interface ChatServiceAsync {

	void inviaMessaggio(String richiestaId, String testo, AsyncCallback<Esito> callback);

	void getMessaggi(String richiestaId, AsyncCallback<List<Messaggio>> callback);
}
