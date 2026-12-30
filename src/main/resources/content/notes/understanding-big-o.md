## What Is Big O Notation?

Big O notation describes an asymptotic upper bound on
how an algorithm's resource usage grows as its input
size increases.

It is commonly used to analyse time and space complexity.

## Common Time Complexities

| Complexity | Name |
| --- | --- |
| O(1) | Constant |
| O(log n) | Logarithmic |
| O(n) | Linear |
| O(n log n) | Linearithmic |
| O(n²) | Quadratic |

## Example: Linear Search

```python
def linear_search(numbers, target):
    for i in range(len(numbers)):
        if numbers[i] == target:
            return i

    return -1
```

## Complexity Analysis

- Best-case time complexity: O(1)
- Worst-case time complexity: O(n)
- Auxiliary space complexity: O(1)

## Conclusion

Understanding algorithm complexity helps us compare
solutions and reason about their scalability.