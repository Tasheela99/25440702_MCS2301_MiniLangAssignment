# Right-associative exponentiation and arithmetic precedence
# expect ast: (- (- (^ 2 (^ 3 2)) 4) (* 1 2))
# expect check: OK
# expect static: 506
# expect dynamic: 506
2 ^ 3 ^ 2 - 4 - 1 * 2
