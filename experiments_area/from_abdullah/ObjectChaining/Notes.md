# Object Chaining — #681

## What chaining means

Method chaining lets me call several methods in one statement.
In my example, I create a Coffee, set its size, sugar and price,
then get its description.

## Why return this works

this refers to the object on which the method was called.
Each setter returns that same Coffee object, allowing the next
method to be called on it.

describe() ends my Coffee chain because it returns a String
instead of a Coffee.

## Chained and separate calls

Both versions create separate Coffee objects with the same values.
Their descriptions are identical because chaining changes how
the calls are written, not the values assigned.

## The void experiment

printName() returns void, so it does not return an object on which
setSugar() can be called.

Tested line:
new Coffee("Latte").printName().setSugar(2);

Exact compiler error:
.\Main.java:17: error: cannot find symbol
new Coffee("Latte").printName().setSugar(2);
^
symbol:   method printName()
location: class Coffee
1 error
error: compilation failed

The invalid line is commented out in the final program.

## Output

--- Chained ---
Latte, size: Large, sugar: 2, price: OMR 2.5
--- Not chained ---
Latte, size: Large, sugar: 2, price: OMR 2.5

## Blockers

An earlier compilation reported:
cannot find symbol
symbol: method printName()
location: class Coffee

