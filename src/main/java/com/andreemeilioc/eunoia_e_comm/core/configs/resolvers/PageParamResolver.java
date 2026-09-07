package com.andreemeilioc.eunoia_e_comm.core.configs.resolvers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Objects;

public class PageParamResolver implements HandlerMethodArgumentResolver {
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(PageParam.class) && parameter.getParameterType().equals(PageParamRequest.class);
    }

    @Override
    public @Nullable Object resolveArgument(
            MethodParameter parameter,
            @Nullable ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            @Nullable WebDataBinderFactory binderFactory
    ) throws Exception {
        PageParam pageParam = parameter.getParameterAnnotation(PageParam.class);

        String pageDirty = webRequest.getParameter("page");
        String sizeDirty = webRequest.getParameter("size");
        String sortBy = webRequest.getParameter("sortBy");
        String sortOrder = webRequest.getParameter("sortOrder");
        String search = webRequest.getParameter("search");

        return new PageParamRequest(
                pageDirty != null ? Integer.parseInt(pageDirty) : Objects.requireNonNull(pageParam).defaultPage(),
                sizeDirty != null ? Integer.parseInt(sizeDirty) : Objects.requireNonNull(pageParam).defaultSize(),
                sortBy != null ? sortBy : Objects.requireNonNull(pageParam).defaultSortBy(),
                sortOrder != null ? sortOrder : Objects.requireNonNull(pageParam).defaultSortOrder(),
                search != null ? search : Objects.requireNonNull(pageParam).defaultSearch()
        );
    }
}
