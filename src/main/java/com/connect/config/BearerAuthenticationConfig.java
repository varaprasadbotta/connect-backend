package com.connect.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.connect.common.auth.CurrentUser;
import com.connect.user.service.AccessTokenService;

@Configuration(proxyBeanMethods = false)
class BearerAuthenticationConfig implements WebMvcConfigurer {

    private final AccessTokenService accessTokens;

    BearerAuthenticationConfig(AccessTokenService accessTokens) {
        this.accessTokens = accessTokens;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.hasParameterAnnotation(CurrentUser.class)
                        && parameter.getParameterType() == long.class;
            }

            @Override
            public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer container,
                    NativeWebRequest request, WebDataBinderFactory binderFactory) {
                return accessTokens.authenticate(request.getHeader(HttpHeaders.AUTHORIZATION));
            }
        });
    }
}
