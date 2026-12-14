#include "HKDF.h"

#define ABORT_ON_ERROR(expr) \
    ret = expr; \
    if (ret != PSA_SUCCESS) { \
        psa_key_derivation_abort(&op); \
        return ret; \
    }

int HKDF::Compute(psa_algorithm_t md, const ByteSpan& ikm, const ByteSpan& salt, const ByteSpan& info, const WritableByteSpan& out) {
    psa_key_derivation_operation_t op = PSA_KEY_DERIVATION_OPERATION_INIT;

    int ret = psa_key_derivation_setup(&op, PSA_ALG_HKDF(md));
    if (ret != PSA_SUCCESS) {
        return ret;
    }

    ABORT_ON_ERROR(psa_key_derivation_set_capacity(&op, out.size()));

    ABORT_ON_ERROR(psa_key_derivation_input_bytes(&op, PSA_KEY_DERIVATION_INPUT_SALT, salt.data(), salt.size()));
    ABORT_ON_ERROR(psa_key_derivation_input_bytes(&op, PSA_KEY_DERIVATION_INPUT_SECRET, ikm.data(), ikm.size()));
    ABORT_ON_ERROR(psa_key_derivation_input_bytes(&op, PSA_KEY_DERIVATION_INPUT_INFO, info.data(), info.size()));

    ABORT_ON_ERROR(psa_key_derivation_output_bytes(&op, out.data(), out.size()));

    return psa_key_derivation_abort(&op);
}