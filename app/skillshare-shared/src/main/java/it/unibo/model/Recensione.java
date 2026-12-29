package it.unibo.model;

import java.io.Serializable;

/** La recensione lasciata da un utente all'altro dopo uno scambio completato. */
@SuppressWarnings("serial")
public class Recensione implements Serializable {
	private String id;
	private String richiestaId;
	private String autoreUsername;
	private String recensitoUsername;
	private int voto;
	private String commento;

	public Recensione() {
	}

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }

	public String getRichiestaId() { return richiestaId; }
	public void setRichiestaId(String richiestaId) { this.richiestaId = richiestaId; }

	public String getAutoreUsername() { return autoreUsername; }
	public void setAutoreUsername(String autoreUsername) { this.autoreUsername = autoreUsername; }

	public String getRecensitoUsername() { return recensitoUsername; }
	public void setRecensitoUsername(String recensitoUsername) { this.recensitoUsername = recensitoUsername; }

	/** Voto da 1 a 5. */
	public int getVoto() { return voto; }
	public void setVoto(int voto) { this.voto = voto; }

	public String getCommento() { return commento; }
	public void setCommento(String commento) { this.commento = commento; }
}
