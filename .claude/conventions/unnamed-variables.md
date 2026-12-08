# Unnamed variables

Name every variable that is declared but never used `_`, wherever Java
allows an unnamed variable: lambda parameters, catch parameters,
pattern variables, try-with-resources variables, enhanced-for
variables and local variables.

This applies to all Java code in all modules, including test code.

Why: `_` shows at a glance that the value is unused on purpose, and
the compiler rejects any later use of it.
