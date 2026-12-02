package com.Employees.EmpAPI.Controller;

import com.Employees.EmpAPI.DTO.CustomerResponse;
import com.Employees.EmpAPI.DTO.FeedbackRequest;
import com.Employees.EmpAPI.DTO.FeedbackResponse;
import com.Employees.EmpAPI.Models.Customer;
import com.Employees.EmpAPI.Service.FeedbackService;
import com.Employees.EmpAPI.enums.FeedbackType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.Employees.EmpAPI.Controller.CustomerController.listOfCustomers;

@RestController
@RequestMapping(path = "/feedback")
public class FeedbackController {
    public record Feedback(String id, String message, String customerId , FeedbackType type){};
    public static List<Feedback> listOfFeedback = FeedbackService.listOfFeedback;
    @Autowired
    FeedbackService feedbackService;


    @GetMapping
    public ResponseEntity<?> getFeedback(){
        List<Feedback> feed = feedbackService.getAllFeedback();
        return ResponseEntity.ok(feed);
    }


    @GetMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> getSpecific(@PathVariable String id){
        for (int i = 0; i < listOfFeedback.size(); i++) {
            Feedback feed = listOfFeedback.get(i);
            if(feed.id.equals(id)){
                FeedbackResponse response =new FeedbackResponse(feed.message,feed.type, feed.customerId,feed.id);
                return ResponseEntity.ok(response);
            }
        }FeedbackResponse response = new FeedbackResponse(
                "Review not found",null, null, id
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }


    @PostMapping
    public ResponseEntity<?> newFeedback(@RequestBody FeedbackRequest newFeed, @RequestHeader(value = "X-Customer-Id", required = false) String customerId){
        if(customerId == null || customerId.isBlank() ){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("X-Customer-Id header is required and cannot be blank.");
        }
        if((newFeed.id == null || newFeed.id.isBlank()) || (newFeed.message == null || newFeed.message.isBlank()) || (newFeed.type == null)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Feedback ID,Type and message are required and cannot be blank.");
        }
        boolean found = false;
        for(Customer customer : listOfCustomers){
            if(customer.id.equals(customerId)){
                found = true;
                break;
            }
        }
        if(!found){
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Customer does not exist.");
        }
        Feedback feed =new Feedback(newFeed.id,newFeed.message,customerId, newFeed.type);
        listOfFeedback.add(feed);
        FeedbackResponse response = new FeedbackResponse(feed.message, newFeed.type,feed.customerId, feed.id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PutMapping(path = "/{id}")
    public ResponseEntity<?> update(@PathVariable String id,@RequestBody Feedback newFeed){
        if( (newFeed.message == null || newFeed.message.isBlank()) || (newFeed.type == null)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Feedback message and Type are required and cannot be blank.");
        }
        Feedback updated = feedbackService.updatee(id, newFeed);
        if(updated != null) {
            return ResponseEntity.ok(updated);
        }
        else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Cannot update. Feedback with ID " + id + " not found.");
        }
    }



    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
         boolean check = feedbackService.deletee(id);
         if(check){
             return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback " + id + " deleted.");

         }else {
             return ResponseEntity
                     .status(HttpStatus.NOT_FOUND) // 404 Not Found
                     .body("Cannot delete. Feedback with ID " + id + " not found.");
         }
    }



    @DeleteMapping
    public ResponseEntity<?> deleteAll (@RequestParam(required = false) Boolean confirm){
        boolean check = feedbackService.deleteAlll(confirm);
        if(!check){
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST) // 400 Bad Request
                    .body("Confirmation required. Add ?confirm=true to delete all feedback.");
        }else {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("All feedback deleted.");
        }

    }
}
