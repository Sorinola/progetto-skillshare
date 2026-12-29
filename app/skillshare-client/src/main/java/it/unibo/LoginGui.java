package it.unibo;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.PasswordTextBox;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Utente;

/** La pagina di login. */
public class LoginGui {

	private final UtenteServiceAsync utenteService = GWT.create(UtenteService.class);

	private final TextBox usernameField = new TextBox();
	private final PasswordTextBox passwordField = new PasswordTextBox();
	private final Button accediButton = new Button("Accedi");
	private final Label messaggioLabel = new Label();

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button registratiButton = new Button("Non hai un account? Registrati");

		mainPanel.add(new HTML("<h1>Accedi a SkillShare</h1>"));
		mainPanel.add(new Label("Username"));
		mainPanel.add(usernameField);
		mainPanel.add(new Label("Password"));
		mainPanel.add(passwordField);
		mainPanel.add(accediButton);
		mainPanel.add(messaggioLabel);
		mainPanel.add(registratiButton);
		RootPanel.get().add(mainPanel);

		messaggioLabel.addStyleName("serverResponseLabelError");
		accediButton.addClickHandler(event -> accedi());
		registratiButton.addClickHandler(event -> new RegistrazioneGui().mostra());
		usernameField.setFocus(true);
	}

	private void accedi() {
		accediButton.setEnabled(false);
		messaggioLabel.setText("");

		utenteService.login(usernameField.getText(), passwordField.getText(), new AsyncCallback<Utente>() {
			@Override
			public void onSuccess(Utente utente) {
				accediButton.setEnabled(true);
				if (utente == null) {
					messaggioLabel.setText("Username o password sbagliati.");
				} else {
					new HomeGui(utente).mostra();
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				accediButton.setEnabled(true);
				messaggioLabel.setText("Errore di collegamento con il server. Riprova.");
			}
		});
	}
}
