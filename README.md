# Interactive Symbolic Mathematics Engine
[![Java CI](https://github.com/anhkhoi1221py-arch/Interactive_Symbolic_Mathematics_Engine/actions/workflows/java-ci.yml/badge.svg)](https://github.com/anhkhoi1221py-arch/Interactive_Symbolic_Mathematics_Engine/actions/workflows/java-ci.yml)
![Java](https://img.shields.io/badge/Java-25-orange)
![GUI](https://img.shields.io/badge/GUI-Swing-blue)
![Tests](https://img.shields.io/badge/Tests-84%20Passed-brightgreen)

A Java Swing application for evaluating and simplifying arithmetic expressions. It draws the original and simplified expression trees side by side and compares three results: direct postfix evaluation, recursive tree evaluation, and evaluation of the simplified tree.

Enter `2^3^2` to see why the result is **512**. The right subtree evaluates `3^2` first, leaving `2^9`. Moving the parentheses to `(2^3)^2` gives **64** instead.

![Swing GUI showing the right-nested power tree and its simplified value of 512](docs/power.png)

## Download

[Download v1.0.0 (.jar)](https://github.com/anhkhoi1221py-arch/Interactive_Symbolic_Mathematics_Engine/releases/download/v1.0.0/SymbolicMathEngine-v1.0.0.jar)

Requires Java 17 or later.

```bash
java -jar SymbolicMathEngine-v1.0.0.jar
```

## Quick start

Install a JDK and make sure both `java` and `javac` are on your PATH. Tested with JDK 25.0.2. The GUI requires a desktop environment. No external libraries are needed.

```sh
git clone https://github.com/anhkhoi1221py-arch/Interactive_Symbolic_Mathematics_Engine.git
cd Interactive_Symbolic_Mathematics_Engine
javac -encoding UTF-8 -d bin src/*.java Test/*.java
java -cp bin Main
```

## Try an expression

Enter `(x+0)*(2+3)`, click **Calculate**, and enter `4` for `x`.

```text
  Original          Simplified
      *                  *
     / \                / \
    +   +      -->     x   5
   / \ / \
  x  0 2  3
```

Even before x has a value, the engine can remove the addition of zero and compute the constant sum 2 + 3. The resulting expression requires just one multiplication.

| Measurement | Original | Simplified |
| --- | --- | --- |
| Expression | `(x + 0) * (2 + 3)` | `x * 5` |
| Nodes | 7 | 3 |
| Height in levels | 3 | 2 |
| Result at x = 4 | 20 | 20 |

### Operators and precedence

Use `^` for exponentiation. The parser groups powers from right to left and evaluates powers before a leading minus. Use parentheses to include the sign in the base.

| Input | Grouping | Result |
| --- | --- | ---: |
| `2^3^2` | `2^(3^2)` | 512 |
| `(2^3)^2` | `8^2` | 64 |
| `-2^2` | `-(2^2)` | -4 |
| `(-2)^2` | `(-2)*(-2)` | 4 |
| `2^-3` | `2^(-3)` | 0.125 |

Both evaluators use Java's `Math.pow`. Some inputs produce non-finite results, such as `NaN` for `(-1)^0.5` or `Infinity` for `0^-1`.

### More examples

| Input | What to look for |
| --- | --- |
| `2+3*4` | Multiplication takes priority, giving 14. |
| `8/4/2` | Division groups from the left, giving 1. |
| `5--3` | The second minus negates 3, giving 8. |
| `(x+0)*(y*1)+(2+3)` | The simplified tree represents `x * y + 5`. |
| `8/(3-3)` | The denominator simplifies to zero and triggers an error. |

The engine supports decimal numbers, variables, parentheses, unary minus, exponentiation and the four basic arithmetic operations. Write multiplication explicitly as `2*x`. Calculations use Java `double` values, so rounding errors are possible. Symbolic operations are limited to local simplification rules. Equation solving and differentiation are outside the current scope.

## System Architecture

The application separates expression processing, evaluation,
simplification, and visualization into dedicated components.

```mermaid
flowchart TD
    A["User Input"] --> B["Lexer"]
    B -->|Tokens| C["Parser"]
    C -->|Shunting-yard Algorithm| D["Postfix Expression"]

    D --> E["Expression Tree"]
    D --> F["Postfix Evaluator"]

    E --> G["Recursive Evaluator"]
    E --> H["Simplifier"]

    H --> I["Simplified Tree"]
    I --> J["Simplified Evaluation"]

    K["Variable Table"] --> F
    K --> G
    K --> J

    F --> L["Results"]
    G --> L
    J --> L

    E --> M["Tree Visualization"]
    I --> M
```

The same postfix expression is used for both stack-based evaluation
and expression tree construction. This allows the system to compare
different evaluation strategies while supporting symbolic
simplification and tree visualization.

## How it works

1. [Lexer](src/Lexer.java) reads the input into an ordered list of tokens. Each token retains its starting position for error reporting.
2. [Parser](src/Parser.java) uses the Shunting-yard algorithm and an operator stack to produce postfix notation. For `(x+0)*(2+3)`, the sequence is `x 0 + 2 3 + *`.
3. [PostfixEvaluator](src/PostfixEvaluator.java) processes this sequence with a stack of numbers. [ExpressionTree](src/ExpressionTree.java) builds a tree using a stack of subtrees. Both pop the right operand first, which preserves the order of subtraction and division.
4. [Evaluator](src/Evaluator.java) visits the tree in postorder, evaluating children before their parent. [VariableTable](src/VariableTable.java) maps variable names to values using a HashMap.
5. [Simplifier](src/Simplifier.java) works from the leaves upward. It folds constants, removes neutral operations and cancels double negation. Processing children first also catches division by zero inside `0*(1/0)`.
6. [CalculatorGUI](src/CalculatorGUI.java) displays the results and tree statistics. [TreePanel](src/TreePanel.java) draws both trees.

### Complexity

Let **n** be the token count, **m** the number of tree nodes and **h** the tree height. These estimates assume constant-time arithmetic and average constant-time variable lookup.

| Operation | Time | Extra space |
| --- | --- | --- |
| Infix to postfix | O(n) | O(n) |
| Tree construction | O(n) | O(n) |
| Postfix evaluation | O(n) | O(n) worst case |
| Recursive evaluation | O(m) | O(h) call stack |
| Simplification | O(m) | O(h) call stack plus up to O(m) new nodes |

One input token can trigger several pops, but each operator enters and leaves the parser stack at most once. This keeps the total parsing time linear. Deeply skewed trees can exhaust the JVM call stack during recursive traversal.

## Tests

After compiling, run all three suites from the repository root.

```sh
java -cp bin EngineTest
java -cp bin SimplifierTest
java -cp bin PowerTest
```

| Suite | Coverage | Passed |
| --- | --- | ---: |
| [EngineTest](Test/EngineTest.java) | Arithmetic, precedence, variables, unary minus and invalid input | 35/35 |
| [SimplifierTest](Test/SimplifierTest.java) | Constant folding, rewrite rules, nested expressions and division by zero | 40/40 |
| [PowerTest](Test/PowerTest.java) | Power grouping, negative exponents, variables and infix round trips | 9/9 |
| **Total** | **All three suites** | **84/84** |

## Performance benchmark

![Evaluation times for original and simplified trees at six input sizes](docs/evaluation.svg)

In the [recorded benchmark](results/performance.csv), the largest input shrank from 1,999 nodes to 999. Evaluation took 17.137 µs on the original tree and 8.415 µs on the simplified tree (2.04× speedup). Simplification itself took 12.155 µs, so simplifying and evaluating once took longer than evaluating the original tree once. These measurements predate exponentiation support.


Run [PerformanceTest](Test/PerformanceTest.java) separately to measure processing time, node count and tree height across input sizes.

```sh
java -cp bin PerformanceTest
```

This command **overwrites [results/performance.csv](results/performance.csv)**. Close the CSV in Excel before running it. Timings are in microseconds and vary with the JVM and machine.

Evaluation speedup divides the time to evaluate the original tree by the time to evaluate the simplified tree. It excludes the cost of simplification. For a single calculation, that cost can outweigh the savings. Reusing a simplified tree across many variable assignments can spread the cost over multiple evaluations.
