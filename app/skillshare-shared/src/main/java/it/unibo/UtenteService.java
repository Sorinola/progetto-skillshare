package it.unibo;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import it.unibo.model.Esito;

/** Le operazioni sugli utenti che il client può chiedere al server. */
@RemoteServiceRelativePath("utente")
public interface UtenteService extends RemoteService {

	/** Crea un nuovo account. Non riesce se manca un campo o se lo username è già usato. */
	Esito registra(String username, String nome, String password);
}
