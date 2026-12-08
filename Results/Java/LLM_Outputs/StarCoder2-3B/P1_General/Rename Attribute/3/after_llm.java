## 3. Refactoring

Refactor the code using the following rules:

-   Use the `DiffBuilder` class to construct a `DiffResult` object.
-   Use the `DiffResult` object to get a `List` of `Diff` objects.
-   Use the `Diff` object to get the field name and the `TriviallyEqual` object.
-   Use the `TriviallyEqual` object to get the left and right values.