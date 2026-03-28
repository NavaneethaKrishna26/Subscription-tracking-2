    package com.subscription_tracking.demo.controller;

    import com.subscription_tracking.demo.DTO.ApiResponse;

    import com.subscription_tracking.demo.DTO.SubscriptionRequestDTO;
    import com.subscription_tracking.demo.DTO.SubscriptionResponseDTO;
    import com.subscription_tracking.demo.service.SubtrackService;
    import jakarta.validation.Valid;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.core.Authentication;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("api")
    public class SubtrackController
    {

        private final SubtrackService subtrackService;
        public SubtrackController(SubtrackService subtrackService){
            this.subtrackService=subtrackService;
        }

        @PostMapping("/subscriptions")//1
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> postCont(@Valid @RequestBody SubscriptionRequestDTO sub, Authentication authentication){
            String name=authentication.getName();
            SubscriptionResponseDTO saved=subtrackService.postSer(sub,name);
            ApiResponse<SubscriptionResponseDTO> apiResponse=new ApiResponse(true,saved,"Resource created successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
        }

        @GetMapping("/subscriptions")//2
        public ResponseEntity<ApiResponse<List<SubscriptionResponseDTO>>> getCont(Authentication authentication){
            List<SubscriptionResponseDTO> list=subtrackService.getAllsub(authentication.getName());
            ApiResponse<List<SubscriptionResponseDTO>> apiResponse=new ApiResponse<>(true,list,"Resource returned successfully");
            return ResponseEntity.ok(apiResponse);
        }

        @PutMapping("/subscriptions/{id}")//3
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> updCont(@Valid @RequestBody SubscriptionRequestDTO sub,@PathVariable Long id, Authentication authentication) {
            String name=authentication.getName();
            SubscriptionResponseDTO saved=subtrackService.updSer(sub,id,name);
            ApiResponse<SubscriptionResponseDTO> updated=new ApiResponse<>(true,saved,"Resource deleted successfully");
            return ResponseEntity.ok(updated);
        }

        @GetMapping("/subscriptions/{id}")//4
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> getASub(@PathVariable Long id,Authentication auth){
            String name=auth.getName();
            SubscriptionResponseDTO sub=subtrackService.getOneSub(id,name);
            ApiResponse<SubscriptionResponseDTO> apiResponse=new ApiResponse<>(true,sub,"Resource returned successfully");
            return ResponseEntity.ok(apiResponse);
        }

        @DeleteMapping("/subscriptions/{id}")//5
        public ResponseEntity<ApiResponse<SubscriptionResponseDTO>> delASub(@PathVariable Long id,Authentication auths){
            String name=auths.getName();
            SubscriptionResponseDTO sub=subtrackService.delSub(id,name);
            ApiResponse<SubscriptionResponseDTO> apiResponse=new ApiResponse<>(true,sub,"Resource deleted successfully");
            return ResponseEntity.ok(apiResponse);
        }

        @GetMapping("/subscriptions/total")//6
        public ResponseEntity<Double> getTotal(Authentication auth){
            String name=auth.getName();
            Double total=subtrackService.getTotal(name);
            return ResponseEntity.ok(total);
        }
        @GetMapping("/subscriptions/active")//7
        public ResponseEntity<ApiResponse<List<SubscriptionResponseDTO>>> getActive(Authentication auth){
            String name=auth.getName();
            List<SubscriptionResponseDTO> list=subtrackService.getActive(name);
            ApiResponse<List<SubscriptionResponseDTO>> apiResponse=new ApiResponse<>(true,list,"Resource retured successfully");
            return ResponseEntity.ok(apiResponse);
        }


    }
