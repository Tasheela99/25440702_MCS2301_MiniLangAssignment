# Division by zero is a runtime error
# expect ast: (/ 10 0)
# expect check: OK
# expect static: RUNTIME ERROR: Division by zero
# expect dynamic: RUNTIME ERROR: Division by zero
10 / 0
