package esprit.canditature.service;

import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureUpdateRequest;
import esprit.canditature.dto.CandidatureResponse;

import java.util.List;

public interface ICandidatureService {

    CandidatureResponse create(CandidatureRequest request);

    List<CandidatureResponse> findAll(Long candidateId, Long jobId);

    CandidatureResponse findById(Long id);

    CandidatureResponse update(Long id, CandidatureUpdateRequest request);

    void delete(Long id);
}