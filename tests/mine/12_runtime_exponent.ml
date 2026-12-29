# Negative exponent is a runtime error
# expect ast: (^ 2 (- 0 1))
# expect check: OK
# expect static: RUNTIME ERROR: Negative exponent
# expect dynamic: RUNTIME ERROR: Negative exponent
2 ^ (0 - 1)
