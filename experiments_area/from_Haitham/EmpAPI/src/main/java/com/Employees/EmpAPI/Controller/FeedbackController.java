package com.Employees.EmpAPI.Controller;

import com.Employees.EmpAPI.DTO.CustomerResponse;
import com.Employees.EmpAPI.DTO.FeedbackRequest;
import com.Employees.EmpAPI.DTO.FeedbackResponse;
import com.Employees.EmpAPI.Models.Customer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

import static com.Employees.EmpAPI.Controller.CustomerController.listOfCustomers;

@RestController
@RequestMapping(path = "/feedback")
public class FeedbackController {
    public record Feedback(String id, String message, String customerId ){};
    public static List<Feedback> listOfFeedback = new ArrayList<>();

    @GetMapping
    public List<Feedback> getEmp(){
        return listOfFeedback;
    }


    @GetMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> getSpecific(@PathVariable String id){
        for (int i = 0; i < listOfFeedback.size(); i++) {
            Feedback feed = listOfFeedback.get(i);
            if(feed.id.equals(id)){
                FeedbackResponse response =new FeedbackResponse(feed.message, feed.customerId,feed.id);
                return ResponseEntity.ok(response);
            }
        }FeedbackResponse response = new FeedbackResponse(
                "Review not found", null, id
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @PostMapping
    public ResponseEntity<?> newFeedback(@RequestBody FeedbackRequest newFeed){
        boolean found = false;
        for(Customer customer : listOfCustomers){
            if(customer.id.equals(newFeed.customerId)){
                found = true;
                break;
            }
        }
        if(!found){
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Customer does not exist.");
        }
        Feedback feed =new Feedback(newFeed.id,newFeed.message,newFeed.customerId);
        listOfFeedback.add(feed);
        FeedbackResponse response = new FeedbackResponse(feed.message,feed.customerId, feed.id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<?> update(@PathVariable String id,@RequestBody Feedback newFeed){
        for (int i = 0; i < listOfFeedback.size(); i++) {
            if(listOfFeedback.get(i).id().equals(id)){
                Feedback xx = new Feedback(listOfFeedback.get(i).id(), newFeed.message , listOfFeedback.get(i).customerId);
                listOfFeedback.set(i,xx);
                return ResponseEntity.ok(xx);
            }
        }return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Cannot update. Feedback with ID " + id + " not found.");
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        for (int i = 0; i < listOfFeedback.size(); i++) {
            if(listOfFeedback.get(i).id().equals(id)){
                listOfFeedback.remove(i);
                return ResponseEntity.ok(listOfFeedback);
            }
        }
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Cannot delete. Feedback with ID " + id + " not found.");
    }




}
