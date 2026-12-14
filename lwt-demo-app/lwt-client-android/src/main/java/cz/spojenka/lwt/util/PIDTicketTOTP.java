package cz.spojenka.lwt.util;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;

import org.bouncycastle.crypto.digests.SHA256Digest;
import org.bouncycastle.crypto.generators.HKDFBytesGenerator;
import org.bouncycastle.crypto.params.HKDFParameters;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;

public class PIDTicketTOTP extends TicketTOTP {

    private static final byte[] SECRET_KEY_INFO = "ticket-totp-seed:v1".getBytes(StandardCharsets.UTF_8);
    private static final int SEED_SECRET_SIZE = 32;

    public PIDTicketTOTP(byte[] secret) {
        super(secret, TimeBasedOneTimePasswordGenerator.TOTP_ALGORITHM_HMAC_SHA256, 6, Duration.ofSeconds(30));
    }

    public static byte[] deriveSeedSecret(byte[] ticketSignature, byte[] derivationSecret) {
        return HKDFUtils.hkdfSha256(ticketSignature, derivationSecret, SECRET_KEY_INFO, SEED_SECRET_SIZE);
    }
}
