package sn.edu.isepat.Yoon.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.dtos.consultation.*;
import sn.edu.isepat.Yoon.dtos.message.*;
import sn.edu.isepat.Yoon.services.EvaluationService;

// ============= EvaluationController =============
@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Évaluations", description = "Gestion des évaluations des experts")
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping
    @PreAuthorize("hasRole('CITOYEN')")
    @Operation(summary = "Évaluer une consultation", description = "Un citoyen évalue une consultation terminée")
    public ResponseEntity<EvaluationResponse> evaluerConsultation(
            @Valid @RequestBody EvaluerConsultationRequest request) {
        log.info("Évaluation de la consultation ID: {}", request.getConsultationId());
        EvaluationResponse response = evaluationService.evaluerConsultation(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/expert/{expertId}")
    @Operation(summary = "Évaluations d'un expert", description = "Récupérer les évaluations d'un expert")
    public ResponseEntity<Page<EvaluationResponse>> getEvaluationsExpert(
            @PathVariable Long expertId,
            @PageableDefault(size = 10, sort = "dateEvaluation", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Récupération des évaluations de l'expert ID: {}", expertId);
        Page<EvaluationResponse> evaluations = evaluationService.getEvaluationsExpert(expertId, pageable);
        return ResponseEntity.ok(evaluations);
    }

    @GetMapping("/consultation/{consultationId}")
    @PreAuthorize("hasAnyRole('CITOYEN', 'EXPERTJURIDIQUE')")
    @Operation(summary = "Évaluation d'une consultation", description = "Récupérer l'évaluation d'une consultation")
    public ResponseEntity<EvaluationResponse> getEvaluationConsultation(@PathVariable Long consultationId) {
        log.info("Récupération de l'évaluation de la consultation ID: {}", consultationId);
        EvaluationResponse evaluation = evaluationService.getEvaluationConsultation(consultationId);
        return ResponseEntity.ok(evaluation);
    }

    @PostMapping("/{evaluationId}/signaler")
    @PreAuthorize("hasRole('EXPERTJURIDIQUE')")
    @Operation(summary = "Signaler une évaluation", description = "Signaler une évaluation inappropriée")
    public ResponseEntity<Void> signalerEvaluation(
            @PathVariable Long evaluationId,
            @RequestParam String motif) {
        log.info("Signalement de l'évaluation ID: {}", evaluationId);
        evaluationService.signalerEvaluation(evaluationId, motif);
        return ResponseEntity.ok().build();
    }
}

