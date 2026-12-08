# Task: Refactor the code below to use a generator.

def fib(n):
    """Return the first n Fibonacci numbers."""
    a, b = 0, 1
    for i in range(n):
        yield a
        a, b = b, a + b


def main():
    for i in fib(10):
        print(i)


if __name__ == "__main__":
    main()

# Complete refactored Python code: