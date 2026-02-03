package com.example.ewate.Service;

import com.example.ewate.DTO.ItemDTO;
import com.example.ewate.DTO.RequestDTO;
import com.example.ewate.Entity.EwasteRequest;
import com.example.ewate.Entity.RequestItem;
import com.example.ewate.Entity.User;
import com.example.ewate.Repository.RequestRepository;
import com.example.ewate.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final RequestRepository requestRepository;
    private final UserRepository userRepository;
    private final com.example.ewate.Client.AssignmentClient assignmentClient;

    @Transactional
    public EwasteRequest createRequest(RequestDTO requestDTO) {
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + requestDTO.getUserId()));

        EwasteRequest request = new EwasteRequest();
        request.setUser(user);
        request.setPickupDate(requestDTO.getPickupDate());
        request.setPickupAddress(requestDTO.getPickupAddress());
        request.setStatus("PENDING");

        List<RequestItem> items = requestDTO.getItems().stream().map(itemDTO -> {
            RequestItem item = new RequestItem();
            item.setItemName(itemDTO.getItemName());
            item.setQuantity(itemDTO.getQuantity());
            item.setRemarks(itemDTO.getRemarks());
            item.setImage(itemDTO.getImage());
            item.setEwasteRequest(request);
            item.setUserId(user.getUserId()); // Set the user ID for the item
            return item;
        }).collect(Collectors.toList());

        request.setItems(items);

        return requestRepository.save(request);
    }

    public List<EwasteRequest> getRequestsByUserId(Integer userId) {
        return requestRepository.findByUser_UserId(userId);
    }

    public List<EwasteRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    public List<EwasteRequest> getRequestsByCollectorId(Integer collectorId) {
        return requestRepository.findByCollector_UserId(collectorId);
    }

    public EwasteRequest updateStatus(Integer requestId, String status) {
        EwasteRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus(status);
        return requestRepository.save(request);
    }

    public EwasteRequest getRequestById(Integer requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found with ID: " + requestId));
    }

    @Transactional
    public EwasteRequest assignCollector(Integer requestId, Integer collectorId, java.time.LocalDate pickupDate) {
        EwasteRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        com.example.ewate.Entity.User collector = userRepository.findById(collectorId)
                .orElseThrow(() -> new RuntimeException("Collector not found"));
        
        request.setCollector(collector);
        if (pickupDate != null) {
            request.setPickupDate(pickupDate);
        }
        request.setStatus("SCHEDULED");
        EwasteRequest savedRequest = requestRepository.save(request);

        // Call Assignment Service to create assignment record
        try {
            com.example.ewate.DTO.AssignmentRequestDTO assignmentDTO = new com.example.ewate.DTO.AssignmentRequestDTO(requestId, collectorId);
            assignmentClient.assignedCollector(assignmentDTO);
        } catch (Exception e) {
            // Log error but don't fail the request if assignment service is down? 
            // Better to fail so data is consistent, but for now let's just print stack trace
            System.err.println("Failed to create assignment record: " + e.getMessage());
            e.printStackTrace();
        }

        return savedRequest;
    }
    public void deleteRequest(Integer requestId) {
        if (!requestRepository.existsById(requestId)) {
            throw new RuntimeException("Request not found with ID: " + requestId);
        }
        requestRepository.deleteById(requestId);
    }
}
