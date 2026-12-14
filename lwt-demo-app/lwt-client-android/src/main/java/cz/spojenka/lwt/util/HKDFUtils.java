package cz.spojenka.lwt.util;

import org.bouncycastle.crypto.digests.SHA256Digest;
import org.bouncycastle.crypto.generators.HKDFBytesGenerator;
import org.bouncycastle.crypto.params.HKDFParameters;

public class HKDFUtils {

    public static byte[] hkdfSha256(byte[] ikm, byte[] salt, byte[] info, int outputLength) {
        HKDFParameters hkdfParams = new HKDFParameters(ikm, salt, info);
        HKDFBytesGenerator hkdf = new HKDFBytesGenerator(SHA256Digest.newInstance());
        hkdf.init(hkdfParams);
        byte[] seed = new byte[outputLength];
        hkdf.generateBytes(seed, 0, seed.length);
        return seed;
    }
}
