package com.portfolio.finance.goal;

import com.portfolio.finance.goal.dto.GoalRequest;
import com.portfolio.finance.goal.dto.GoalResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/goals")
@Tag(name = "Goals", description = "Savings goals and their progress")
public class GoalController {

    private final GoalService service;

    public GoalController(GoalService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List goals with their progress, closest deadline first")
    public Page<GoalResponse> list(
            @Parameter(description = "Only goals of this account")
            @RequestParam(required = false) Long accountId,
            @ParameterObject @PageableDefault(size = 20, sort = "deadline", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return service.list(accountId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a goal by id")
    public GoalResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a goal")
    public ResponseEntity<GoalResponse> create(@RequestBody @Valid GoalRequest request) {
        GoalResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a goal")
    public GoalResponse update(@PathVariable Long id, @RequestBody @Valid GoalRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a goal")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
