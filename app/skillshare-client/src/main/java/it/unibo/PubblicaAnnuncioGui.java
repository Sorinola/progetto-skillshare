package it.unibo;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextArea;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Annuncio;
import it.unibo.model.Esito;
import it.unibo.model.Utente;

/**
 * La pagina con il modulo per pubblicare un annuncio e, sotto, gli annunci dell'utente.
 * Ogni annuncio ha i pulsanti Modifica (riempie il modulo) ed Elimina.
 */
public class PubblicaAnnuncioGui {

	private final AnnuncioServiceAsync annuncioService = GWT.create(AnnuncioService.class);

	private final Utente utente;
	private final TextBox titoloField = new TextBox();
	private final TextBox competenzaField = new TextBox();
	private final TextArea descrizioneField = new TextArea();
	private final TextBox disponibilitaField = new TextBox();
	private final TextBox controprestazioneField = new TextBox();
	private final Button pubblicaButton = new Button("Pubblica");
	private final Button annullaButton = new Button("Annulla modifica");
	private final HTML titoloModulo = new HTML("<h1>Pubblica un annuncio</h1>");
	private final Label messaggioLabel = new Label();
	private final VerticalPanel mieiAnnunciPanel = new VerticalPanel();

	/** L'id dell'annuncio che si sta modificando, oppure null se si sta pubblicando un annuncio nuovo. */
	private String idInModifica = null;

	public PubblicaAnnuncioGui(Utente utente) {
		this.utente = utente;
	}

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button homeButton = new Button("Torna alla home");
		descrizioneField.setVisibleLines(4);
		descrizioneField.setCharacterWidth(40);
		mieiAnnunciPanel.setSpacing(8);

		mainPanel.add(titoloModulo);
		mainPanel.add(new Label("Titolo"));
		mainPanel.add(titoloField);
		mainPanel.add(new Label("Competenza che insegni"));
		mainPanel.add(competenzaField);
		mainPanel.add(new Label("Descrizione"));
		mainPanel.add(descrizioneField);
		mainPanel.add(new Label("Disponibilità (giorni e orari)"));
		mainPanel.add(disponibilitaField);
		mainPanel.add(new Label("Cosa chiedi in cambio"));
		mainPanel.add(controprestazioneField);
		HorizontalPanel pulsantiModulo = new HorizontalPanel();
		pulsantiModulo.setSpacing(5);
		pulsantiModulo.add(pubblicaButton);
		pulsantiModulo.add(annullaButton);
		annullaButton.setVisible(false);
		mainPanel.add(pulsantiModulo);
		mainPanel.add(messaggioLabel);
		mainPanel.add(new HTML("<h2>I miei annunci</h2>"));
		mainPanel.add(mieiAnnunciPanel);
		mainPanel.add(homeButton);
		RootPanel.get().add(mainPanel);

		pubblicaButton.addClickHandler(event -> {
			if (idInModifica == null) {
				pubblica();
			} else {
				salvaModifica();
			}
		});
		annullaButton.addClickHandler(event -> {
			esciDallaModifica();
			messaggioLabel.setText("");
		});
		homeButton.addClickHandler(event -> new HomeGui(utente).mostra());
		titoloField.setFocus(true);
		caricaMieiAnnunci();
	}

	/** Crea un Annuncio con i testi scritti nel modulo. */
	private Annuncio leggiModulo() {
		Annuncio annuncio = new Annuncio();
		annuncio.setTitolo(titoloField.getText());
		annuncio.setCompetenza(competenzaField.getText());
		annuncio.setDescrizione(descrizioneField.getText());
		annuncio.setDisponibilita(disponibilitaField.getText());
		annuncio.setControprestazione(controprestazioneField.getText());
		return annuncio;
	}

	private void pubblica() {
		Annuncio annuncio = leggiModulo();

		pubblicaButton.setEnabled(false);
		messaggioLabel.setText("Pubblicazione in corso...");

		annuncioService.pubblica(annuncio, new AsyncCallback<Esito>() {
			@Override
			public void onSuccess(Esito esito) {
				pubblicaButton.setEnabled(true);
				mostraMessaggio(esito.getMessaggio(), !esito.isRiuscito());
				if (esito.isRiuscito()) {
					svuotaModulo();
					caricaMieiAnnunci();
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				pubblicaButton.setEnabled(true);
				mostraMessaggio("Errore di collegamento con il server. Riprova.", true);
			}
		});
	}

	private void salvaModifica() {
		Annuncio annuncio = leggiModulo();
		annuncio.setId(idInModifica);

		pubblicaButton.setEnabled(false);
		messaggioLabel.setText("Salvataggio in corso...");

		annuncioService.modifica(annuncio, new AsyncCallback<Esito>() {
			@Override
			public void onSuccess(Esito esito) {
				pubblicaButton.setEnabled(true);
				mostraMessaggio(esito.getMessaggio(), !esito.isRiuscito());
				if (esito.isRiuscito()) {
					esciDallaModifica();
					caricaMieiAnnunci();
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				pubblicaButton.setEnabled(true);
				mostraMessaggio("Errore di collegamento con il server. Riprova.", true);
			}
		});
	}

	private void elimina(Annuncio annuncio) {
		if (!Window.confirm("Vuoi davvero eliminare l'annuncio \"" + annuncio.getTitolo() + "\"?")) {
			return;
		}
		annuncioService.rimuovi(annuncio.getId(), new AsyncCallback<Esito>() {
			@Override
			public void onSuccess(Esito esito) {
				mostraMessaggio(esito.getMessaggio(), !esito.isRiuscito());
				if (esito.isRiuscito()) {
					if (annuncio.getId().equals(idInModifica)) {
						esciDallaModifica();
					}
					caricaMieiAnnunci();
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				mostraMessaggio("Errore di collegamento con il server. Riprova.", true);
			}
		});
	}

	/** Riempie il modulo con i dati dell'annuncio e passa alla modalità modifica. */
	private void entraInModifica(Annuncio annuncio) {
		idInModifica = annuncio.getId();
		titoloField.setText(annuncio.getTitolo());
		competenzaField.setText(annuncio.getCompetenza());
		descrizioneField.setText(annuncio.getDescrizione());
		disponibilitaField.setText(annuncio.getDisponibilita());
		controprestazioneField.setText(annuncio.getControprestazione());
		titoloModulo.setHTML("<h1>Modifica annuncio</h1>");
		pubblicaButton.setText("Salva modifiche");
		annullaButton.setVisible(true);
		messaggioLabel.setText("");
		titoloField.setFocus(true);
	}

	/** Svuota il modulo e torna alla pubblicazione di un annuncio nuovo. */
	private void esciDallaModifica() {
		idInModifica = null;
		svuotaModulo();
		titoloModulo.setHTML("<h1>Pubblica un annuncio</h1>");
		pubblicaButton.setText("Pubblica");
		annullaButton.setVisible(false);
	}

	private void caricaMieiAnnunci() {
		annuncioService.getMiei(new AsyncCallback<List<Annuncio>>() {
			@Override
			public void onSuccess(List<Annuncio> annunci) {
				mieiAnnunciPanel.clear();
				if (annunci.isEmpty()) {
					mieiAnnunciPanel.add(new Label("Non hai ancora pubblicato annunci."));
				}
				for (Annuncio annuncio : annunci) {
					mieiAnnunciPanel.add(creaRiga(annuncio));
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				mostraMessaggio("Impossibile caricare i tuoi annunci. Riprova.", true);
			}
		});
	}

	/** Il riquadro con i dati di un annuncio e i pulsanti Modifica ed Elimina. */
	private VerticalPanel creaRiga(Annuncio annuncio) {
		VerticalPanel riga = new VerticalPanel();
		riga.addStyleName("annuncio");
		Label titolo = new Label(annuncio.getTitolo() + " (" + annuncio.getCompetenza() + ")");
		titolo.addStyleName("annuncioTitolo");
		riga.add(titolo);
		riga.add(new Label(annuncio.getDescrizione()));
		riga.add(new Label("Disponibilità: " + annuncio.getDisponibilita()));
		riga.add(new Label("In cambio chiede: " + annuncio.getControprestazione()));

		Button modificaButton = new Button("Modifica");
		Button eliminaButton = new Button("Elimina");
		modificaButton.addClickHandler(event -> entraInModifica(annuncio));
		eliminaButton.addClickHandler(event -> elimina(annuncio));
		HorizontalPanel pulsanti = new HorizontalPanel();
		pulsanti.setSpacing(5);
		pulsanti.add(modificaButton);
		pulsanti.add(eliminaButton);
		riga.add(pulsanti);
		return riga;
	}

	private void svuotaModulo() {
		titoloField.setText("");
		competenzaField.setText("");
		descrizioneField.setText("");
		disponibilitaField.setText("");
		controprestazioneField.setText("");
	}

	private void mostraMessaggio(String testo, boolean errore) {
		messaggioLabel.setText(testo);
		messaggioLabel.setStyleName("serverResponseLabelError", errore);
	}
}
