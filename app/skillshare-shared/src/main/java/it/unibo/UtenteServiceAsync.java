package it.unibo;

import com.google.gwt.user.client.rpc.AsyncCallback;

import it.unibo.model.Esito;

/** Versione asincrona di UtenteService, usata dal client. */
public interface UtenteServiceAsync {

	void registra(String username, String nome, String password, AsyncCallback<Esito> callback);
}
