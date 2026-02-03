package com.example.ewate.Client;

import com.example.ewate.DTO.AssignmentRequestDTO;
import com.example.ewate.DTO.AssignmentResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ASSIGNMENT-SERVICE")
public interface AssignmentClient {

    @PostMapping("/api/assignments")
    AssignmentResponseDTO assignedCollector(@RequestBody AssignmentRequestDTO requestDTO);
}
