def factorial(n):
    # Initialize the result as 1 (since the factorial of 0 is 1)
    result = 1

    # Loop from 1 to n (inclusive)
    for i in range(1, n + 1):
        result *= i  # Multiply result by the current number

    return result


# Example usage:
number = 5
print(f"The factorial of {number} is: {factorial(number)}")
