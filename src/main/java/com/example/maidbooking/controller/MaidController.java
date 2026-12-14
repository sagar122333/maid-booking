package com.example.maidbooking.controller;

import com.example.maidbooking.dto.request.MaidSearchRequest;
import com.example.maidbooking.dto.request.OnboardMaidRequest;
import com.example.maidbooking.dto.response.MaidResponse;
import com.example.maidbooking.service.MaidSearchService;
import com.example.maidbooking.service.MaidService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/maids")
@RequiredArgsConstructor
public class MaidController {

    private final MaidService maidService;
    private final MaidSearchService searchService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaidResponse onboard(@Valid @RequestBody OnboardMaidRequest request) {
        return maidService.onboard(request);
    }

    @GetMapping("/{maidId}")
    public MaidResponse get(@PathVariable Long maidId) {
        return maidService.get(maidId);
    }

    @GetMapping("/search")
    public List<MaidResponse> search(@Valid @ParameterObject MaidSearchRequest request) {
        return searchService.search(request);
    }
}
