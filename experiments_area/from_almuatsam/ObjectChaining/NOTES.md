# Object chaining notes

## Limitation: chaining a method that returns `void`

A method chain only works if each method returns an object. A `void` method returns nothing, so the next call in the chain has nothing to call on.

Test: a `void printLabel()` method was added to a scratch copy of `Coffee` and chained in the middle:

```java
c.setName("Mocha").printLabel().setPrice(2.0);
```

Exact compiler error:

```
Main.java:4: error: void cannot be dereferenced
        c.setName("Mocha").printLabel().setPrice(2.0);
                                       ^
1 error
```

Fix: make the method return `this` (as `setName`, `setSugarSpoons` and `setPrice` do), or end the chain at the `void` method. The invalid call is not in the project, so the project compiles.
