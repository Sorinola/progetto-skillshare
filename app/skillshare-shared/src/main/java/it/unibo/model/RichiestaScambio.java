package it.unibo.model;

import java.io.Serializable;

/** Una richiesta di scambio inviata da un utente all'autore di un annuncio. */
@SuppressWarnings("serial")
public class RichiestaScambio implements Serializable {
	private String id;
	private String annuncioId;
	private String richiedenteUsername;
	private String destinatarioUsername;
	private String proposta;
	private StatoRichiesta stato = StatoRichiesta.IN_ATTESA;
	private long dataCreazione;

	public RichiestaScambio() {
	}

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }

	public String getAnnuncioId() { return annuncioId; }
	public void setAnnuncioId(String annuncioId) { this.annuncioId = annuncioId; }

	public String getRichiedenteUsername() { return richiedenteUsername; }
	public void setRichiedenteUsername(String richiedenteUsername) { this.richiedenteUsername = richiedenteUsername; }

	public String getDestinatarioUsername() { return destinatarioUsername; }
	public void setDestinatarioUsername(String destinatarioUsername) { this.destinatarioUsername = destinatarioUsername; }

	public String getProposta() { return proposta; }
	public void setProposta(String proposta) { this.proposta = proposta; }

	public StatoRichiesta getStato() { return stato; }
	public void setStato(StatoRichiesta stato) { this.stato = stato; }

	public long getDataCreazione() { return dataCreazione; }
	public void setDataCreazione(long dataCreazione) { this.dataCreazione = dataCreazione; }
}
