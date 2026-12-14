package com.example.maidbooking.service;

import com.example.maidbooking.dto.request.OnboardMaidRequest;
import com.example.maidbooking.dto.response.MaidResponse;
import com.example.maidbooking.entity.Maid;
import com.example.maidbooking.exception.ResourceNotFoundException;
import com.example.maidbooking.repository.MaidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaidService {

    private final MaidRepository maidRepository;

    @Transactional
    public MaidResponse onboard(OnboardMaidRequest request) {
        return MaidResponse.from(maidRepository.save(request.toEntity()));
    }

    @Transactional(readOnly = true)
    public MaidResponse get(Long id) {
        return MaidResponse.from(maidRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maid", id)));
    }

    @Transactional
    public Maid lockMaid(Long id) {
        return maidRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maid", id));
    }
}
