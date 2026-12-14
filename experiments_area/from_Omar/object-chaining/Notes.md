# Notes — Object Chaining

## What Is Object Chaining & Why `return this;` Works
Object chaining is calling multiple methods one after another in a single expression using dot notation (`obj.a().b().c()`). It works when each setter-style method returns `this`, which passes the current object instance to the next method call in the chain. A method returning `void` cannot be chained because it produces no object reference for the next dot.

*Source used:* Java method chaining / fluent API documentation & `CustomerResponse.java` example.

## Step 6 Compiler Error (`void` Return Type)
When changing a method to return `void` and calling another method after it (for example `order.setSize("large").setShots(2)`):