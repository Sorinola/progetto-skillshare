package it.unibo.model;

import java.io.Serializable;

/** Un'offerta di lezione pubblicata da un utente nel marketplace. */
@SuppressWarnings("serial")
public class Annuncio implements Serializable {
	private String id;
	private String autoreUsername;
	private String titolo;
	private String competenza;
	private String descrizione;
	private String disponibilita;
	private String controprestazione;
	private long dataCreazione;

	public Annuncio() {
	}

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }

	public String getAutoreUsername() { return autoreUsername; }
	public void setAutoreUsername(String autoreUsername) { this.autoreUsername = autoreUsername; }

	public String getTitolo() { return titolo; }
	public void setTitolo(String titolo) { this.titolo = titolo; }

	public String getCompetenza() { return competenza; }
	public void setCompetenza(String competenza) { this.competenza = competenza; }

	public String getDescrizione() { return descrizione; }
	public void setDescrizione(String descrizione) { this.descrizione = descrizione; }

	public String getDisponibilita() { return disponibilita; }
	public void setDisponibilita(String disponibilita) { this.disponibilita = disponibilita; }

	public String getControprestazione() { return controprestazione; }
	public void setControprestazione(String controprestazione) { this.controprestazione = controprestazione; }

	/** Data di creazione in millisecondi (System.currentTimeMillis()). */
	public long getDataCreazione() { return dataCreazione; }
	public void setDataCreazione(long dataCreazione) { this.dataCreazione = dataCreazione; }
}
