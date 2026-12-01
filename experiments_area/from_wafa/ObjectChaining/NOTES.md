
-DTO stands for Data Transfer Object is  simple class used to transfer data between the client and the API without exposing the model directly.

-request DTO contains the fields that the client is allowed to send.

-response DTO contains the fields that the API returns to the client.

#Why do we separate them?
separate request and response DTO because the client does not need to send or receive all the fields from the model.

#Object Chaining: i used return this in CustomerResponse and FeedbackResponse to call multiple methods on the same object.

#What client no longer control: choose customer ID or feedback ID when creating an object because the service generates the ID automatically.

#Source
-Trainer CustomerResponse.java
-Trainer CustomerController.java


#Blockers 
no blocker 
