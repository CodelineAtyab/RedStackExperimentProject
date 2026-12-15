# Object Chaining

## What is object chaining?
Object chaining means calling multiple methods on the same object in a single statement.

## Why return this?
`return this;` returns the current object, allowing another method to be called directly.

## Chaining vs. Non-chaining
Both produce the same result, but chaining makes the code shorter and cleaner.

## Void Method
A method that returns `void` cannot be chained because it does not return an object.

Expected compiler error: `void cannot be dereferenced`

## Source
Trainer's `CustomerResponse.java` example (commit `43687de`).

## Blockers
No blockers.