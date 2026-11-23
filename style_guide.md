| Element                   | Convention                        | Example                 |
|---------------------------|-----------------------------------|-------------------------|
| Package                   | all lowercase, reverse domain     | `com.stellarith.util`   |
| Class                     | UpperCamelCase (PascalCase), noun | `OrderService`          |
| Interface                 | UpperCamelCase, noun or adjective | `Comparable`, `List`    |
| Enum type                 | UpperCamelCase, noun              | `OrderStatus`           |
| Enum constant             | UPPER_SNAKE_CASE                  | `IN_PROGRESS`           |
| Record                    | UpperCamelCase, noun              | `Point`                 |
| Annotation                | UpperCamelCase                    | `@Override`, `@NotNull` |
| Method                    | lowerCamelCase, verb              | `calculateTotal()`      |
| Variable / field          | lowerCamelCase, noun              | `customerName`          |
| Parameter                 | lowerCamelCase                    | `userId`                |
| Constant (`static final`) | UPPER_SNAKE_CASE                  | `MAX_RETRY_COUNT`       |
| Generic type parameter    | single uppercase letter           | `T`, `E`, `K`, `V`      |

Make sure to import `code_style.xml`.