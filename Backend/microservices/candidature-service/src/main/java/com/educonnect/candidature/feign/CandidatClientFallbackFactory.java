package com.educonnect.candidature.feign;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class CandidatClientFallbackFactory implements FallbackFactory<CandidatClient> {

    @Override
    public CandidatClient create(Throwable cause) {
        return id -> {
            throw RemoteFailureMapper.toException(cause);
        };
    }
}
