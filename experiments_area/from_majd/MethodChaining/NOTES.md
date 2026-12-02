## What is method chaining?
Calling multiple methods one after another in a single expression (`obj.a().b().c()`) instead of repeating the object reference on separate lines.

## Why `return this;`?
`this` refers to the current object instance. Returning `this` hands that same object reference to the next method call in the chain.

## Blockers / Gotchas
- **Wrong return type:** The method's return type must match the object's type (for example, `PizzaClass`), not `String` or `void`.
- **`void` method:** `return this;` fails with `incompatible types: unexpected return value`.
- **Mismatched type:** `return this;` inside a `String` method fails with `incompatible types: PizzaClass cannot be converted to String`.