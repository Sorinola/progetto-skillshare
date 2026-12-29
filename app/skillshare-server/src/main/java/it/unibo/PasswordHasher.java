package it.unibo;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Trasforma le password in hash, così nel database non sono mai in chiaro. */
public class PasswordHasher {

	private static final int ITERAZIONI = 210_000;
	private static final int BYTE_SALE = 16;
	private static final int BIT_HASH = 256;

	/** Restituisce "sale:hash". Il sale è casuale: due password uguali danno hash diversi. */
	public String calcolaHash(String password) {
		byte[] sale = new byte[BYTE_SALE];
		new SecureRandom().nextBytes(sale);
		Base64.Encoder encoder = Base64.getEncoder();
		return encoder.encodeToString(sale) + ":" + encoder.encodeToString(pbkdf2(password, sale));
	}

	/** Dice se la password corrisponde all'hash salvato. */
	public boolean verifica(String password, String hashSalvato) {
		String[] parti = hashSalvato.split(":");
		byte[] sale = Base64.getDecoder().decode(parti[0]);
		byte[] atteso = Base64.getDecoder().decode(parti[1]);
		return MessageDigest.isEqual(atteso, pbkdf2(password, sale));
	}

	private byte[] pbkdf2(String password, byte[] sale) {
		try {
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), sale, ITERAZIONI, BIT_HASH);
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA512").generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Impossibile calcolare l'hash della password", e);
		}
	}
}
