package esprit.canditature.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "applications",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_candidate_job",
                columnNames = {"candidate_id", "job_id"}))
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifiants de CANDIDAT et JOB : pas de @ManyToOne (autres bases de donnees)
    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(nullable = false, length = 1000)
    private String motivation;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    public Candidature() {}

    public Candidature(Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.motivation = motivation;
        this.applicationDate = applicationDate;
    }

    @PrePersist
    public void beforeInsert() {
        if (applicationDate == null) applicationDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long v) { candidateId = v; }
    public Long getJobId() { return jobId; }
    public void setJobId(Long v) { jobId = v; }
    public String getMotivation() { return motivation; }
    public void setMotivation(String v) { motivation = v; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate v) { applicationDate = v; }
}