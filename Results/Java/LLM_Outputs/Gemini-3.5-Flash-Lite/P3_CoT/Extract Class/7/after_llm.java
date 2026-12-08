### Step-by-Step Code Smells and Issues

1. **Single Responsibility Principle (SRP) Violation**: The `ArrayViaElementArgumentReturnTypeResolver` class is responsible for resolving function return types for SQM/SQL trees, but it also contains a static utility method (`resolveArrayType`) dealing with low-level array type construction using `TypeConfiguration`, `Dialect`, and Java reflection (`Array.newInstance`).
2. **Misplaced Responsibility**: Array type construction details are domain-specific logic that would be better encapsulated inside a helper or factory class (such as `ArrayTypeHelper`), keeping the return type resolver focused purely on resolution logic.
3. **Dead / Unused Code in