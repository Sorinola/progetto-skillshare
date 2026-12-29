package it.unibo;

import com.google.gwt.user.client.rpc.AsyncCallback;

import it.unibo.model.Esito;
import it.unibo.model.Utente;

/** Versione asincrona di UtenteService, usata dal client. */
public interface UtenteServiceAsync {

	void registra(String username, String nome, String password, AsyncCallback<Esito> callback);

	void login(String username, String password, AsyncCallback<Utente> callback);

	void getUtenteCorrente(AsyncCallback<Utente> callback);

	void logout(AsyncCallback<Void> callback);
}
