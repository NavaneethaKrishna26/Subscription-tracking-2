    package com.subscription_tracking.demo.controller;

    import com.subscription_tracking.demo.DTO.ApiResponse;

    import com.subscription_tracking.demo.DTO.SubscriptionRequestDTO;
    import com.subscription_tracking.demo.DTO.SubscriptionResponseDTO;
    import com.subscription_tracking.demo.service.SubtrackService;
    import jakarta.validation.Valid;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.access.prepost.PreAuthorize;
    import org.springframework.security.core.Authentication;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("/api")
    public class SubtrackController {

        private final SubtrackService subtrackService;

        public SubtrackController(SubtrackService subtrackService){
            this.subtrackService = subtrackService;
        }

        // 1️⃣ CREATE
        @PostMapping("/subscriptions")
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> postCont(
                @Valid @RequestBody SubscriptionRequestDTO sub,
                Authentication authentication) {

            String username = authentication.getName();

            SubscriptionResponseDTO saved =
                    subtrackService.postSer(sub, username);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, saved, "Resource created successfully"));
        }

        // 2️⃣ GET ALL
        @GetMapping("/subscriptions")
        public ResponseEntity<ApiResponse<List<SubscriptionResponseDTO>>> getCont(
                Authentication authentication) {

            String username = authentication.getName();

            List<SubscriptionResponseDTO> list =
                    subtrackService.getAllsub(username);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, list, "Resources fetched successfully")
            );
        }

        // 3️⃣ UPDATE
        @PutMapping("/subscriptions/{id}")
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> updCont(
                @Valid @RequestBody SubscriptionRequestDTO sub,
                @PathVariable Long id,
                Authentication authentication) {

            String username = authentication.getName();

            SubscriptionResponseDTO updated =
                    subtrackService.updSer(sub, id, username);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, updated, "Resource updated successfully")
            );
        }

        // 4️⃣ GET ONE
        @GetMapping("/subscriptions/{id}")
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> getASub(
                @PathVariable Long id,
                Authentication authentication) {

            String username = authentication.getName();

            SubscriptionResponseDTO sub =
                    subtrackService.getOneSub(id, username);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, sub, "Resource fetched successfully")
            );
        }

        // 5️⃣ DELETE
        @DeleteMapping("/subscriptions/{id}")
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> delASub(
                @PathVariable Long id,
                Authentication authentication) {

            String username = authentication.getName();

            SubscriptionResponseDTO deleted =
                    subtrackService.delSub(id, username);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, deleted, "Resource deleted successfully")
            );
        }

        // 6️⃣ TOTAL
        @GetMapping("/subscriptions/total")
        public ResponseEntity<ApiResponse<Double>> getTotal(Authentication authentication) {

            String username = authentication.getName();

            Double total = subtrackService.getTotal(username);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, total, "Total calculated successfully")
            );
        }

        // 7️⃣ ACTIVE
        @GetMapping("/subscriptions/active")
        public ResponseEntity<ApiResponse<List<SubscriptionResponseDTO>>> getActive(
                Authentication authentication) {

            String username = authentication.getName();

            List<SubscriptionResponseDTO> list =
                    subtrackService.getActive(username);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, list, "Active subscriptions fetched")
            );
        }
    }