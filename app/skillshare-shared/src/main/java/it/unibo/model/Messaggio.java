package it.unibo.model;

import java.io.Serializable;

/** Un messaggio della chat legata a una richiesta di scambio. */
@SuppressWarnings("serial")
public class Messaggio implements Serializable {
	private String id;
	private String richiestaId;
	private String mittenteUsername;
	private String testo;
	private long dataInvio;

	public Messaggio() {
	}

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }

	public String getRichiestaId() { return richiestaId; }
	public void setRichiestaId(String richiestaId) { this.richiestaId = richiestaId; }

	public String getMittenteUsername() { return mittenteUsername; }
	public void setMittenteUsername(String mittenteUsername) { this.mittenteUsername = mittenteUsername; }

	public String getTesto() { return testo; }
	public void setTesto(String testo) { this.testo = testo; }

	public long getDataInvio() { return dataInvio; }
	public void setDataInvio(long dataInvio) { this.dataInvio = dataInvio; }
}
