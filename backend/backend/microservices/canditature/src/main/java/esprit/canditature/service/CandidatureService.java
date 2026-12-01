package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Candidature;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.CandidatureRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CandidatureService implements ICandidatureService {

    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(
            CandidatureRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @Override
    public CandidatureResponse create(CandidatureRequest request) {

        LocalDate date = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La date de candidature ne peut pas être dans le futur.");
        }

        // Vérifier que le candidat existe dans le microservice Candidat.
        Candidate candidate = candidatClient.findById(request.candidateId());

        // Vérifier que le job existe dans le microservice Job.
        JobResponse job = jobClient.findById(request.jobId());

        // Vérifier que le job est disponible.
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ConflictException(
                    "Impossible de postuler : ce job n'est pas disponible.");
        }

        // Un candidat ne peut postuler qu'une seule fois au même job.
        if (repository.existsByCandidateIdAndJobId(
                request.candidateId(), request.jobId())) {
            throw new ConflictException(
                    "Ce candidat a déjà postulé à ce job.");
        }

        Candidature candidature = new Candidature(
                request.candidateId(),
                request.jobId(),
                request.motivation(),
                date
        );

        try {
            Candidature saved = repository.saveAndFlush(candidature);
            return toResponse(saved, candidate, job);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException(
                    "Ce candidat a déjà postulé à ce job.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidatureResponse> findAll(Long candidateId, Long jobId) {

        List<Candidature> candidatures;

        if (candidateId != null && jobId != null) {
            candidatures = repository.findAll().stream()
                    .filter(c -> candidateId.equals(c.getCandidateId())
                            && jobId.equals(c.getJobId()))
                    .toList();

        } else if (candidateId != null) {
            candidatures = repository.findByCandidateId(candidateId);

        } else if (jobId != null) {
            candidatures = repository.findByJobId(jobId);

        } else {
            candidatures = repository.findAll();
        }

        return candidatures.stream().map(c -> {
            Candidate candidate = candidatClient.findById(c.getCandidateId());
            JobResponse job = jobClient.findById(c.getJobId());

            return toResponse(c, candidate, job);
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CandidatureResponse findById(Long id) {

        Candidature candidature = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature avec id " + id + " introuvable."));

        Candidate candidate = candidatClient.findById(
                candidature.getCandidateId());

        JobResponse job = jobClient.findById(
                candidature.getJobId());

        return toResponse(candidature, candidate, job);
    }

    @Override
    public CandidatureResponse update(
            Long id,
            CandidatureUpdateRequest request) {

        Candidature candidature = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature avec id " + id + " introuvable."));

        if (request.motivation() != null) {
            if (request.motivation().isBlank()) {
                throw new IllegalArgumentException(
                        "La motivation ne peut pas être vide.");
            }

            candidature.setMotivation(request.motivation());
        }

        if (request.applicationDate() != null) {
            if (request.applicationDate().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "La date de candidature ne peut pas être dans le futur.");
            }

            candidature.setApplicationDate(request.applicationDate());
        }

        Candidature saved = repository.save(candidature);

        Candidate candidate = candidatClient.findById(
                saved.getCandidateId());

        JobResponse job = jobClient.findById(
                saved.getJobId());

        return toResponse(saved, candidate, job);
    }

    @Override
    public void delete(Long id) {

        Candidature candidature = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature avec id " + id + " introuvable."));

        repository.delete(candidature);
    }

    private CandidatureResponse toResponse(
            Candidature candidature,
            Candidate candidate,
            JobResponse job) {

        return new CandidatureResponse(
                candidature.getId(),
                candidature.getMotivation(),
                candidature.getApplicationDate(),
                candidate,
                job
        );
    }
}