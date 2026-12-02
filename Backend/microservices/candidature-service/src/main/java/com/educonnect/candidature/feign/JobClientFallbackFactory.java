package com.educonnect.candidature.feign;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class JobClientFallbackFactory implements FallbackFactory<JobClient> {

    @Override
    public JobClient create(Throwable cause) {
        return id -> {
            throw RemoteFailureMapper.toException(cause);
        };
    }
}
