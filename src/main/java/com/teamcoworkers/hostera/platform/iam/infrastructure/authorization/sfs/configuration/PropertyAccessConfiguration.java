package com.teamcoworkers.hostera.platform.iam.infrastructure.authorization.sfs.configuration;

import com.teamcoworkers.hostera.platform.iam.infrastructure.authorization.sfs.pipeline.PropertyAccessInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registers the interceptor that limits the requests to the properties of the organization of the user. */
@Configuration
public class PropertyAccessConfiguration implements WebMvcConfigurer {
    private final PropertyAccessInterceptor propertyAccessInterceptor;

    public PropertyAccessConfiguration(PropertyAccessInterceptor propertyAccessInterceptor) {
        this.propertyAccessInterceptor = propertyAccessInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(propertyAccessInterceptor).addPathPatterns("/api/**");
    }
}
