# NOTES – Object chaining

**What it is:** calling several methods one after another on the same object in one line, like `a.first().second().third()`.

**Why `return this;`:** each setter returns the same object, so the next dot has an object to work on. A `void` method returns nothing, so the chain stops.

**Source:** CustomerResponse.java

## Output
--- Chained ---
Margherita, large, thin crust, 8 slices
--- Not chained ---
Margherita, large, thin crust, 8 slices

## Step 6: chaining a void method
I made `setSize` return `void`. The compiler said:

Main.java:7: error: void cannot be dereferenced
.setCrust("thin")

`setSize` returns nothing, so I can't call `.setCrust` on it. (I also got `incompatible types: unexpected return value` where I left `return this;` in a void method.) I changed everything back afterwards.

## Blockers
No blockers. Harder than expected: <one sentence>