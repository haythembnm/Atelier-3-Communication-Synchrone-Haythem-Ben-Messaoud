package com.educonnect.candidature.feign;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;

final class RemoteFailureMapper {

    private RemoteFailureMapper() {
    }

    static RuntimeException toException(Throwable cause) {
        if (cause instanceof FeignException.NotFound notFound) {
            return notFound;
        }
        if (cause instanceof DecodeException decodeException) {
            return decodeException;
        }
        return new RemoteServiceUnavailableException("Un service distant est indisponible.", cause);
    }
}
