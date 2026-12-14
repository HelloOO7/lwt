#pragma once

#include "psa/crypto.h"
#include "CryptoTypes.h"
#include "CommonTypes.h"

class HKDF {
public:
    static int Compute(psa_algorithm_t md, const ByteSpan& ikm, const ByteSpan& salt, const ByteSpan& info, const WritableByteSpan& out);
};

template<psa_algorithm_t MdAlg>
class HKDFWithMD {
public:
    static int Compute(const ByteSpan& ikm, const ByteSpan& salt, const ByteSpan& info, const WritableByteSpan& out) {
        return HKDF::Compute(MdAlg, ikm, salt, info, out);
    }
};

using HKDF_SHA256 = HKDFWithMD<PSA_ALG_SHA_256>;
