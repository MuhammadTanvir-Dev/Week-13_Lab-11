
package service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class PinHasher {

	private PinHasher() {
	}

	public static String sha256(String pin) {

		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] hashedPin = digest.digest(pin.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hashedPin);

		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("PIN hashing failed.", e);
		}
	}

//	// Temporarily added to generate sample PIN hashes
//	public static void main(String[] args) {
//		System.out.println("PIN 1234: " + sha256("1234"));
//		System.out.println("PIN 5678: " + sha256("5678"));
//	}
}
