package it.unibo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Un iscritto a SkillShare. Lo username lo identifica in modo univoco. */
@SuppressWarnings("serial")
public class Utente implements Serializable {
	private String username;
	private String passwordHash;
	private String nome;
	private String bio;
	private String fotoUrl;
	private List<String> tagCompetenze = new ArrayList<>();

	public Utente() {
	}

	public Utente(String username, String passwordHash, String nome) {
		this.username = username;
		this.passwordHash = passwordHash;
		this.nome = nome;
	}

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }

	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

	public String getNome() { return nome; }
	public void setNome(String nome) { this.nome = nome; }

	public String getBio() { return bio; }
	public void setBio(String bio) { this.bio = bio; }

	public String getFotoUrl() { return fotoUrl; }
	public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

	public List<String> getTagCompetenze() { return tagCompetenze; }
	public void setTagCompetenze(List<String> tagCompetenze) { this.tagCompetenze = tagCompetenze; }
}
